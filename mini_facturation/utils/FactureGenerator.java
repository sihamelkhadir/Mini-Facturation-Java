package utils;
import models.Panier;
import models.Produit;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Map;

public class FactureGenerator {
      private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.00");
      public static void generateFactureHTML(Panier panier, String fileName) {
        if (panier == null || fileName == null || fileName.isEmpty()) return;

        try (FileWriter writer = new FileWriter(fileName)) {
            String htmlContent = buildFactureHtml(panier);
            writer.write(htmlContent);
            System.out.println("Facture HTML générée : " + fileName);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void generateFacturePDF(Panier panier, String fileName) {
        // Pour l'instant on crée juste un HTML avec extension .pdf
        if (!fileName.toLowerCase().endsWith(".pdf")) fileName += ".pdf";
        generateFactureHTML(panier, fileName);
    }

    private static String buildFactureHtml(Panier panier) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><head><meta charset='UTF-8'><title>Facture</title></head><body>");
        sb.append("<h1>FACTURE</h1><table border='1' cellpadding='10'>");
        sb.append("<tr><th>Produit</th><th>Quantité</th><th>Prix Unitaire</th><th>Sous-total</th></tr>");

        for (Map.Entry<Produit, Integer> entry : panier.getItems().entrySet()) {
            Produit p = entry.getKey();
            int qte = entry.getValue();
            double sousTotal = p.getPrix() * qte;
            sb.append("<tr>");
            sb.append("<td>").append(p.getNom()).append("</td>");
            sb.append("<td>").append(qte).append("</td>");
            sb.append("<td>").append(DECIMAL_FORMAT.format(p.getPrix())).append("</td>");
            sb.append("<td>").append(DECIMAL_FORMAT.format(sousTotal)).append("</td>");
            sb.append("</tr>");
        }

        sb.append("<tr><td colspan='3'>TOTAL</td><td>").append(DECIMAL_FORMAT.format(panier.getTotal())).append("</td></tr>");
        sb.append("</table></body></html>");
        return sb.toString();
    }
}
