package ui;
import database.DatabaseConnection;
import models.Panier;
import models.Produit;
import utils.FactureGenerator;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Map;
public class FactureUI extends JFrame {

    private JTable tableFactures;
    private DefaultTableModel model;
    private Panier panier;

    public FactureUI(Panier panier) {
        this.panier = panier;

        setTitle("Gestion des Factures");
        setSize(900, 600);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color background = new Color(230, 133, 199);
        Color buttonColor = new Color(107, 7, 74);
        getContentPane().setBackground(background);

        model = new DefaultTableModel(new String[]{"ID Facture", "Client", "Date", "Total"}, 0);
        tableFactures = new JTable(model);
        tableFactures.setBackground(new Color(245, 215, 240));
        tableFactures.setForeground(Color.BLACK);
        tableFactures.setGridColor(Color.GRAY);
        tableFactures.setRowHeight(25);
        tableFactures.getTableHeader().setBackground(buttonColor);
        tableFactures.getTableHeader().setForeground(Color.WHITE);
        tableFactures.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));

        add(new JScrollPane(tableFactures), BorderLayout.CENTER);

        JPanel panelBoutons = new JPanel(new FlowLayout());
        panelBoutons.setBackground(background);

        JButton addBtn = new JButton("Ajouter Facture");
        JButton editBtn = new JButton("Modifier Facture");
        JButton deleteBtn = new JButton("Supprimer Facture");
        JButton printBtn = new JButton("Imprimer Facture PDF");
        JButton refreshBtn = new JButton("Rafraîchir");

        JButton[] buttons = {addBtn, editBtn, deleteBtn, printBtn, refreshBtn};
        for (JButton btn : buttons) {
            btn.setBackground(buttonColor);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Tahoma", Font.BOLD, 16));
            btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            panelBoutons.add(btn);
        }

        add(panelBoutons, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> ajouterFacture());
        editBtn.addActionListener(e -> modifierFacture());
        deleteBtn.addActionListener(e -> supprimerFacture());
        printBtn.addActionListener(e -> imprimerFacture());
        refreshBtn.addActionListener(e -> refreshTable());

        refreshTable();
        setVisible(true);
    }

    // Rafraîchir le tableau
    private void refreshTable() {
        model.setRowCount(0);
        try (Connection con = DatabaseConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(
                    "SELECT f.id, c.nom, f.date_facture, f.total " +
                    "FROM facture f JOIN client c ON f.client_id = c.id"
            );
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getDate("date_facture"),
                        rs.getDouble("total")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }

private void ajouterFacture() {
    if (panier.getItems().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Le panier est vide !");
        return;
    }

    
    String clientIdStr = JOptionPane.showInputDialog(this, "Entrez l'ID du client :");
    if (clientIdStr == null || clientIdStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "ID du client invalide !");
        return;
    }

    int clientId;
    try {
        clientId = Integer.parseInt(clientIdStr);
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "ID du client invalide !");
        return;
    }

    try (Connection con = DatabaseConnection.getConnection()) {
        con.setAutoCommit(false);

        double total = panier.getTotal();

       
        PreparedStatement psFacture = con.prepareStatement(
                "INSERT INTO facture(client_id, date_facture, total) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
        );
        psFacture.setInt(1, clientId);
        psFacture.setDate(2, new java.sql.Date(System.currentTimeMillis()));
        psFacture.setDouble(3, total);
        psFacture.executeUpdate();

        ResultSet rs = psFacture.getGeneratedKeys();
        int factureId = 0;
        if (rs.next()) factureId = rs.getInt(1);

       
        PreparedStatement psDetails = con.prepareStatement(
                "INSERT INTO details_facture(facture_id, produit_id, quantite, sous_total) VALUES (?, ?, ?, ?)"
        );

        for (Map.Entry<Produit, Integer> entry : panier.getItems().entrySet()) {
            Produit produit = entry.getKey();
            int quantite = entry.getValue();
            double sousTotal = produit.getPrix() * quantite;

            psDetails.setInt(1, factureId);
            psDetails.setInt(2, produit.getId());
            psDetails.setInt(3, quantite);
            psDetails.setDouble(4, sousTotal);
            psDetails.executeUpdate();

            // Mettre à jour le stock produit
            PreparedStatement psStock = con.prepareStatement(
                    "UPDATE produit SET quantite = quantite - ? WHERE id = ?"
            );
            psStock.setInt(1, quantite);
            psStock.setInt(2, produit.getId());
            psStock.executeUpdate();
        }

        con.commit();

        // Générer PDF
        FactureGenerator.generateFacturePDF(panier, "facture_" + factureId + ".pdf");

        JOptionPane.showMessageDialog(this,
                "Facture ajoutée avec succès !\nID : " + factureId + "\nPDF généré.");

        refreshTable();

       

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Erreur SQL : " + e.getMessage());
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
    }
}
    private void modifierFacture() {
        int selectedRow = tableFactures.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une facture !");
            return;
        }
        JOptionPane.showMessageDialog(this, "Modification non implémentée pour l'instant.");
    }

    private void supprimerFacture() {
        int selectedRow = tableFactures.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une facture !");
            return;
        }

        int factureId = (int) model.getValueAt(selectedRow, 0);
        int option = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer cette facture ?", "Confirmer", JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement("DELETE FROM facture WHERE id=?");
                ps.setInt(1, factureId);
                ps.executeUpdate();
                refreshTable();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
            }
        }
    }

    private void imprimerFacture() {
        int selectedRow = tableFactures.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une facture !");
            return;
        }

        int factureId = (int) model.getValueAt(selectedRow, 0);
        FactureGenerator.generateFactureHTML(panier, "facture_" + factureId + ".html");
        JOptionPane.showMessageDialog(this, "Facture générée !");
    }

    public static void main(String[] args) {
        Panier panier = new Panier(1); // <-- Fournir un clientId existant
        SwingUtilities.invokeLater(() -> new FactureUI(panier));
    }
}
