package utils;
import models.Panier;
import models.Produit;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.DecimalFormat;
import java.util.Map;
public class PDFGenerator {

    public static void generateFacture(Panier panier, String fileName) {
        DecimalFormat df = new DecimalFormat("#,##0.00"); 

        if (panier == null || fileName == null || fileName.isEmpty()) {
            System.err.println("Erreur : Le panier ou le nom de fichier est invalide.");
            return;
        }

        try (FileWriter writer = new FileWriter(fileName, false)) {

            // Date actuelle
            LocalDateTime now = LocalDateTime.now();
            String date = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            // Début HTML
            writer.write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Facture</title>");
            writer.write("<style>");
            writer.write("table { border-collapse: collapse; width: 70%; margin:auto; }");
            writer.write("th, td { border: 1px solid #000; padding: 8px; text-align: center; }");
            writer.write("th { background-color: #f2f2f2; }");
            writer.write("</style></head><body>");
            writer.write("<h1 style='text-align:center;'>FACTURE</h1>");
            writer.write("<p style='text-align:center;'>Date : " + date + "</p>");
            writer.write("<table>");
            writer.write("<tr><th>Produit</th><th>Quantité</th><th>Prix Unitaire</th><th>Sous-total</th></tr>");

            // Lignes du panier
            for (Map.Entry<Produit, Integer> entry : panier.getItems().entrySet()) {
                Produit p = entry.getKey();
                int qty = entry.getValue();
                double sousTotal = p.getPrix() * qty;

                writer.write("<tr>");
                writer.write("<td>" + p.getNom() + "</td>");
                writer.write("<td>" + qty + "</td>");
                writer.write("<td>" + df.format(p.getPrix()) + " DH</td>");
                writer.write("<td>" + df.format(sousTotal) + " DH</td>");
                writer.write("</tr>");
            }

            // Total
            writer.write("<tr style='font-weight:bold;'>");
            writer.write("<td colspan='3'>TOTAL</td>");
            writer.write("<td>" + df.format(panier.getTotal()) + " DH</td>");
            writer.write("</tr>");

            writer.write("</table></body></html>");

            System.out.println("Facture HTML créée : " + fileName);

        } catch (IOException e) {
            System.err.println("Erreur lors de la création de la facture : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
