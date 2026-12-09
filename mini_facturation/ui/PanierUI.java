package ui;
import database.DatabaseConnection;
import models.Panier;
import models.Produit;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class PanierUI extends JFrame {

    private JComboBox<Produit> produitsCombo;
    private JTextField quantiteField;
    private JTextArea affichagePanier;
    private Panier panier;

    public PanierUI(Panier panier) {
        this.panier = panier;

        setTitle("Panier");
        setSize(850, 800);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color background = new Color(240, 248, 255);
        Color panelColor = new Color(230, 180, 240);
        Color buttonColor = new Color(138, 10, 97);
        Color textColor = new Color(70, 0, 70);

        getContentPane().setBackground(background);

        // ---------------------------------------------------------
        // TOP : Sélection produit + quantité
        // ---------------------------------------------------------
        JPanel top = new JPanel(new GridLayout(2, 3, 10, 10));
        top.setBackground(panelColor);
        top.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titreProduits = new JLabel("Liste des Produits :");
        titreProduits.setFont(new Font("Arial", Font.BOLD, 20));
        titreProduits.setForeground(textColor);

        JLabel titreQuantite = new JLabel("Quantité :");
        titreQuantite.setFont(new Font("Arial", Font.BOLD, 20));
        titreQuantite.setForeground(textColor);

        top.add(titreProduits);
        top.add(titreQuantite);
        top.add(new JLabel(""));

        produitsCombo = new JComboBox<>();
        produitsCombo.setFont(new Font("Arial", Font.BOLD, 18));

        quantiteField = new JTextField("1");
        quantiteField.setFont(new Font("Arial", Font.BOLD, 20));
        quantiteField.setHorizontalAlignment(JTextField.CENTER);

        JButton ajouterBtn = new JButton("Ajouter au Panier");
        ajouterBtn.setBackground(buttonColor);
        ajouterBtn.setForeground(Color.WHITE);
        ajouterBtn.setFont(new Font("Tahoma", Font.BOLD, 18));

        top.add(produitsCombo);
        top.add(quantiteField);
        top.add(ajouterBtn);

        add(top, BorderLayout.NORTH);

        // ---------------------------------------------------------
        // CENTRE : Affichage du panier
        // ---------------------------------------------------------
        affichagePanier = new JTextArea();
        affichagePanier.setEditable(false);
        affichagePanier.setFont(new Font("Courier New", Font.BOLD, 20));
        affichagePanier.setBackground(new Color(255, 240, 250));
        affichagePanier.setForeground(textColor);

        add(new JScrollPane(affichagePanier), BorderLayout.CENTER);

        // ---------------------------------------------------------
        // Action bouton
        // ---------------------------------------------------------
        ajouterBtn.addActionListener(e -> ajouterAuPanier());

        // Charger produits & afficher le panier
        chargerProduits();
        afficherPanier();
    }

    // ---------------------------------------------------------
    // Charger liste des produits
    // ---------------------------------------------------------
    private void chargerProduits() {
        try (Connection con = DatabaseConnection.getConnection()) {

            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM produit");

            while (rs.next()) {
                produitsCombo.addItem(
                        new Produit(
                                rs.getInt("id"),
                                rs.getString("nom"),
                                rs.getDouble("prix")
                        )
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement produits : " + e.getMessage());
        }
    }

    // ---------------------------------------------------------
    // Ajouter un produit au panier
    // ---------------------------------------------------------
    private void ajouterAuPanier() {

        Produit p = (Produit) produitsCombo.getSelectedItem();

        if (p == null) {
            JOptionPane.showMessageDialog(this, "Aucun produit sélectionné !");
            return;
        }

        int qte;

        try {
            qte = Integer.parseInt(quantiteField.getText());
            if (qte <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantité invalide !");
            return;
        }

        panier.ajouter(p, qte);
        afficherPanier();
    }

    // ---------------------------------------------------------
    // Afficher le panier à l’écran
    // ---------------------------------------------------------
    private void afficherPanier() {

        StringBuilder sb = new StringBuilder();

        panier.getItems().forEach((produit, quantite) -> {
            double sousTotal = quantite * produit.getPrix();

            sb.append(produit.getNom())
              .append(" x ")
              .append(quantite)
              .append(" = ")
              .append(String.format("%.2f DH", sousTotal))
              .append("\n");
        });

        sb.append("\nTOTAL : ")
          .append(String.format("%.2f DH", panier.getTotal()))
          .append(" DH");

        affichagePanier.setText(sb.toString());
    }
}

























