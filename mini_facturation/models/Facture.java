package models;
import java.time.LocalDateTime;
import java.util.HashMap;
public class Facture {
    private int id;
    private LocalDateTime date;
    private HashMap<Produit, Integer> details;
    private double total;
    public Facture(HashMap<Produit, Integer> details, double total) {
        this.date = LocalDateTime.now();
        this.details = details;
        this.total = total;
    }
    public int getId() { 
        return id; 
    }

    public LocalDateTime getDate() { 
        return date; 
    }

    public HashMap<Produit, Integer> getDetails() { 
        return details; 
    }

    public double getTotal() { 
        return total; 
    }
    public void setId(int id) { 
        this.id = id; 
    }

    public void setDate(LocalDateTime date) { 
        this.date = date; 
    }

    public void setDetails(HashMap<Produit, Integer> details) { 
        this.details = details; 
    }

    public void setTotal(double total) { 
        this.total = total; 
    }
}
