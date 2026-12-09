package ui;

import database.DatabaseConnection;
import models.Produit;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.sql.*;

public class ProduitUI extends JFrame {

    private JTextField nomField;
    private JTextField prixField;
    private DefaultListModel<Produit> produitModel = new DefaultListModel<>();
    private JList<Produit> liste;

    public ProduitUI() {
        setTitle("Gestion des Produits");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 248, 255));
        setLayout(new BorderLayout(10, 10));

        // -------------------------
        // Formulaire Ajouter Produit
        // -------------------------
        JPanel form = new JPanel();
        form.setBackground(new Color(245, 164, 226));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel nomLabel = new JLabel("Nom :");
        nomLabel.setForeground(new Color(102, 0, 102));
        nomLabel.setFont(new Font("Arial", Font.BOLD, 20));

        nomField = new JTextField();
        nomField.setBackground(new Color(255, 255, 224));
        nomField.setBorder(new LineBorder(new Color(219, 20, 53), 3, true));
        nomField.setFont(new Font("Verdana", Font.PLAIN, 20));

        JLabel prixLabel = new JLabel("Prix :");
        prixLabel.setForeground(new Color(102, 0, 102));
        prixLabel.setFont(new Font("Arial", Font.BOLD, 20));

        prixField = new JTextField();
        prixField.setBackground(new Color(255, 255, 224));
        prixField.setBorder(new LineBorder(new Color(219, 20, 53), 3, true));
        prixField.setFont(new Font("Verdana", Font.PLAIN, 20));

        form.add(nomLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(nomField);
        form.add(Box.createVerticalStrut(10));
        form.add(prixLabel);
        form.add(Box.createVerticalStrut(5));
        form.add(prixField);

        form.setPreferredSize(new Dimension(850, 200));
        add(form, BorderLayout.NORTH);

        // -------------------------
        // Liste des produits
        // -------------------------
        liste = new JList<>(produitModel);
        liste.setBackground(new Color(245, 181, 231));
        liste.setForeground(Color.DARK_GRAY);
        liste.setFont(new Font("Courier New", Font.PLAIN, 25));
        liste.setSelectionBackground(new Color(135, 20, 111));
        liste.setSelectionForeground(Color.WHITE);

        add(new JScrollPane(liste), BorderLayout.CENTER);

        // -------------------------
        // Panel des boutons
        // -------------------------
        JPanel panelActions = new JPanel(new FlowLayout());
        panelActions.setBackground(new Color(240, 248, 255));

        JButton ajouterBtn = new JButton("Ajouter");
        ajouterBtn.setBackground(new Color(143, 14, 114));
        ajouterBtn.setForeground(Color.WHITE);
        ajouterBtn.setFont(new Font("Tahoma", Font.BOLD, 20));
        ajouterBtn.setFocusPainted(false);
        ajouterBtn.setBorder(new LineBorder(Color.WHITE, 3, true));
        ajouterBtn.addActionListener(e -> ajouterProduit());
        panelActions.add(ajouterBtn);

        JButton modifierBtn = new JButton("Modifier");
        modifierBtn.setBackground(new Color(50, 50, 200));
        modifierBtn.setForeground(Color.WHITE);
        modifierBtn.setFont(new Font("Tahoma", Font.BOLD, 20));
        modifierBtn.setFocusPainted(false);
        modifierBtn.setBorder(new LineBorder(Color.WHITE, 3, true));
        modifierBtn.addActionListener(e -> modifierProduit());
        panelActions.add(modifierBtn);

        JButton supprimerBtn = new JButton("Supprimer");
        supprimerBtn.setBackground(new Color(200, 0, 60));
        supprimerBtn.setForeground(Color.WHITE);
        supprimerBtn.setFont(new Font("Tahoma", Font.BOLD, 20));
        supprimerBtn.setFocusPainted(false);
        supprimerBtn.setBorder(new LineBorder(Color.WHITE, 3, true));
        supprimerBtn.addActionListener(e -> supprimerProduit());
        panelActions.add(supprimerBtn);

        add(panelActions, BorderLayout.SOUTH);

        // Charger les produits
        chargerProduits();

        pack();
        setVisible(true);
    }

    // -------------------------
    // Méthodes CRUD
    // -------------------------
    private void ajouterProduit() {
        String nom = nomField.getText().trim();
        if (nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire !");
            return;
        }

        double prix;
        try {
            prix = Double.parseDouble(prixField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Le prix doit être un nombre !");
            return;
        }

        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO produit(nom, prix) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, nom);
            ps.setDouble(2, prix);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            int id = 0;
            if (rs.next()) id = rs.getInt(1);

            produitModel.addElement(new Produit(id, nom, prix));

            JOptionPane.showMessageDialog(this, "Produit ajouté !");
            nomField.setText("");
            prixField.setText("");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void modifierProduit() {
        Produit selected = liste.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit !");
            return;
        }

        JTextField nomFieldMod = new JTextField(selected.getNom());
        JTextField prixFieldMod = new JTextField(String.valueOf(selected.getPrix()));

        Object[] message = {"Nom :", nomFieldMod, "Prix :", prixFieldMod};
        int option = JOptionPane.showConfirmDialog(this, message, "Modifier Produit", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            String nouveauNom = nomFieldMod.getText().trim();
            double nouveauPrix;

            try {
                nouveauPrix = Double.parseDouble(prixFieldMod.getText());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Le prix doit être un nombre !");
                return;
            }

            try (Connection con = DatabaseConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE produit SET nom = ?, prix = ? WHERE id = ?"
                );
                ps.setString(1, nouveauNom);
                ps.setDouble(2, nouveauPrix);
                ps.setInt(3, selected.getId());
                ps.executeUpdate();

                selected.setNom(nouveauNom);
                selected.setPrix(nouveauPrix);
                liste.repaint();

                JOptionPane.showMessageDialog(this, "Produit modifié !");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }

    private void supprimerProduit() {
        Produit selected = liste.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un produit !");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this, "Voulez-vous vraiment supprimer ce produit ?", "Confirmation", JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DatabaseConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM produit WHERE id = ?"
            );
            ps.setInt(1, selected.getId());
            ps.executeUpdate();

            produitModel.removeElement(selected);
            JOptionPane.showMessageDialog(this, "Produit supprimé !");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void chargerProduits() {
        try (Connection con = DatabaseConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM produit");

            while (rs.next()) {
                produitModel.addElement(new Produit(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getDouble("prix")
                ));
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ProduitUI::new);
    }
}
