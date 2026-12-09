package ui;
import database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
public class ClientUI extends JFrame {

    private JTable tableClients;
    private DefaultTableModel model;

    public ClientUI() {
        setTitle("Gestion des Clients");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 245, 245));

        // ----------------------------
        // TABLE DES CLIENTS
        // ----------------------------
        model = new DefaultTableModel(
                new String[]{"ID", "Nom","prenom", "Email", "Téléphone", "Adresse"}, 
                0
        );

        tableClients = new JTable(model);
        refreshTable();
        styliserTable();

        add(new JScrollPane(tableClients), BorderLayout.CENTER);

        // ----------------------------
        // BOUTONS D'ACTION
        // ----------------------------
        JPanel panelBoutons = new JPanel(new FlowLayout());
        panelBoutons.setBackground(new Color(245, 245, 245));

        JButton addBtn     = creerBouton("Ajouter Client", new Color(28, 138, 156));
        JButton editBtn    = creerBouton("Modifier Client", new Color(181, 11, 110));
        JButton deleteBtn  = creerBouton("Supprimer Client", new Color(220, 20, 60));
        JButton refreshBtn = creerBouton("Rafraîchir", new Color(60, 179, 113));

        panelBoutons.add(addBtn);
        panelBoutons.add(editBtn);
        panelBoutons.add(deleteBtn);
        panelBoutons.add(refreshBtn);

        add(panelBoutons, BorderLayout.SOUTH);

        // ----------------------------
        // ACTIONS DES BOUTONS
        // ----------------------------
        addBtn.addActionListener(e -> ajouterClient());
        editBtn.addActionListener(e -> modifierClient());
        deleteBtn.addActionListener(e -> supprimerClient());
        refreshBtn.addActionListener(e -> refreshTable());

        setVisible(true);
    }

    // -------------------------------------------------------------
    // Styliser la table
    // -------------------------------------------------------------
    private void styliserTable() {
        tableClients.setBackground(new Color(230, 230, 250));
        tableClients.setForeground(Color.BLACK);
        tableClients.setGridColor(Color.GRAY);
        tableClients.setRowHeight(25);

        tableClients.getTableHeader().setBackground(new Color(100, 149, 237));
        tableClients.getTableHeader().setForeground(Color.WHITE);
        tableClients.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
    }

    // -------------------------------------------------------------
    // Créer un bouton stylisé
    // -------------------------------------------------------------
    private JButton creerBouton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        return btn;
    }

    // -------------------------------------------------------------
    // RÉFRESH TABLE
    // -------------------------------------------------------------
    private void refreshTable() {
        model.setRowCount(0);

        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM client")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("telephone"),
                        rs.getString("adresse")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }

    // -------------------------------------------------------------
    // AJOUTER CLIENT
    // -------------------------------------------------------------
    private void ajouterClient() {

        JTextField nomField     = new JTextField();
        JTextField emailField   = new JTextField();
        JTextField prenomField   = new JTextField();
        JTextField telField     = new JTextField();
        JTextField adresseField = new JTextField();

        Object[] form = {
                "Nom:", nomField,
                "Prénom:", prenomField,
                "Email:", emailField,
                "Téléphone:", telField,
                "Adresse:", adresseField
        };

        int option = JOptionPane.showConfirmDialog(this, form, "Ajouter Client", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {

            if (nomField.getText().isEmpty() || emailField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Le nom et l'email sont obligatoires !");
                return;
            }

            try (Connection con = DatabaseConnection.getConnection()) {

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO client(nom, prenom, email, telephone, adresse) VALUES (?, ?, ?, ?, ?)"
                );

                ps.setString(1, nomField.getText());
                ps.setString(2, prenomField.getText());
                ps.setString(3, emailField.getText());
                ps.setString(4, telField.getText());
                ps.setString(5, adresseField.getText());

                ps.executeUpdate();
                refreshTable();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
            }
        }
    }

    // -------------------------------------------------------------
    // MODIFIER CLIENT
    // -------------------------------------------------------------
    private void modifierClient() {

        int row = tableClients.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client !");
            return;
        }

        int clientId = (int) model.getValueAt(row, 0);

        JTextField nomField     = new JTextField((String) model.getValueAt(row, 1));
        JTextField prenomField  = new JTextField((String) model.getValueAt(row, 2));
        JTextField emailField   = new JTextField((String) model.getValueAt(row, 3));
        JTextField telField     = new JTextField((String) model.getValueAt(row, 4));
        JTextField adresseField = new JTextField((String) model.getValueAt(row, 5));

        Object[] form = {
                "Nom:", nomField,
                "Prénom:", prenomField,
                "Email:", emailField,
                "Téléphone:", telField,
                "Adresse:", adresseField
        };

        int option = JOptionPane.showConfirmDialog(this, form, "Modifier Client", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try (Connection con = DatabaseConnection.getConnection()) {

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE client SET nom=?, prenom=?, email=?, telephone=?, adresse=? WHERE id=?"
                );

                ps.setString(1, nomField.getText());
                ps.setString(2, prenomField.getText());
                ps.setString(3, emailField.getText());
                ps.setString(4, telField.getText());
                ps.setString(5, adresseField.getText());
                ps.setInt(6, clientId);

                ps.executeUpdate();
                refreshTable();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
            }
        }
    }

    // -------------------------------------------------------------
    // SUPPRIMER CLIENT
    // -------------------------------------------------------------
    private void supprimerClient() {

        int row = tableClients.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un client !");
            return;
        }

        int clientId = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Voulez-vous vraiment supprimer ce client ?", 
                "Confirmation", 
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DatabaseConnection.getConnection()) {

                PreparedStatement ps = con.prepareStatement("DELETE FROM client WHERE id=?");
                ps.setInt(1, clientId);
                ps.executeUpdate();
                refreshTable();

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
            }
        }
    }

    // -------------------------------------------------------------
    // MAIN TEST
    // -------------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientUI::new);
    }
}
