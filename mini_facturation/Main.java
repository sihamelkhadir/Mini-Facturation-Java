import javax.swing.*;
import java.awt.*;
import models.Panier;
import ui.PanierUI;
import ui.ProduitUI;
import ui.FactureUI;
import ui.ClientUI;
public class Main {

    public static void main(String[] args) {
        JFrame menu = new JFrame("Mini Facturation");
        menu.setSize(1000, 800);
        menu.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        menu.setLayout(new GridLayout(4, 1, 10, 14));
        menu.setLocationRelativeTo(null);

        JButton clientBtn = new JButton("Ajouter client");
        JButton produitsBtn = new JButton("Gestion Produits");
        JButton panierBtn = new JButton("Panier");
        JButton factureBtn = new JButton("Enregistrer Facture");

        clientBtn.setBackground(new Color(83, 234, 253));
        clientBtn.setForeground(Color.WHITE);
        produitsBtn.setBackground(new Color(56, 213, 190));
        produitsBtn.setForeground(Color.WHITE);
        panierBtn.setBackground(new Color(52, 166, 244));
        panierBtn.setForeground(Color.WHITE);
        factureBtn.setBackground(new Color(33, 188, 255));
        factureBtn.setForeground(Color.WHITE);

        clientBtn.setFont(new Font("Lombok", Font.BOLD, 30));
        produitsBtn.setFont(new Font("Lombok", Font.BOLD, 30));
        panierBtn.setFont(new Font("Polya", Font.BOLD, 30));
        factureBtn.setFont(new Font("Polya", Font.BOLD, 30));
        int clientId = 1; 
        Panier panier = new Panier(clientId);

        clientBtn.addActionListener(e -> new ClientUI().setVisible(true));
        produitsBtn.addActionListener(e -> new ProduitUI().setVisible(true));
        panierBtn.addActionListener(e -> new PanierUI(panier).setVisible(true));
        factureBtn.addActionListener(e -> new FactureUI(panier).setVisible(true));

        menu.add(clientBtn);
        menu.add(produitsBtn);
        menu.add(panierBtn);
        menu.add(factureBtn);

        menu.setVisible(true);
    }
}













