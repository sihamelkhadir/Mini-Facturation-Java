package models;
import java.util.HashMap;
public class Panier {
    private HashMap<Produit, Integer> items = new HashMap<>();
    public void ajouter(Produit p, int quantite) {
        items.put(p, items.getOrDefault(p, 0) + quantite);
    }
    private int clientId;
    public Panier(int clientId) { this.clientId = clientId; }
    public int getClientId() { return clientId; }
    public HashMap<Produit, Integer> getItems() {
        return items;
    }
    public double getTotal() {
        double total = 0;
        for (Produit p : items.keySet()) {
            total += p.getPrix() * items.get(p);
        }
        return total;
    }
    public void setItems(HashMap<Produit, Integer> items) {
        this.items = items;
    }
    




    
    
}












