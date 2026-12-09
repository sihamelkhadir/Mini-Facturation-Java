package models;
public class Produit {
    private int id;
    private String nom;
    private double prix;
    public Produit(int id, String nom, double prix) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
    }
    public Produit(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
    }
    public int getId() { 
        return id; 
    }
   public String getNom() { 
        return nom; 
    }
   public double getPrix() { 
        return prix; 
    }
    public void setId(int id) { 
        this.id = id; 
    }
    public void setNom(String nom) { 
        this.nom = nom; 
    }
    public void setPrix(double prix) { 
        this.prix = prix; 
    }
    public String toString() {
        return String.format("%s | %.2f DH", nom, prix);
    }
}
