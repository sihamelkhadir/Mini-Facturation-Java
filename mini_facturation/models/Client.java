package models;
public class Client {
    private int id;
    private String nom;
    private String email;
     private String prenom ;
    private String telephone;
    private String adresse;
    public Client(int id, String nom, String prenom,String email, String telephone, String adresse) {
        this.id = id;
        this.nom = nom;
        this.prenom=prenom;
        this.email = email;
        this.telephone = telephone;
        this.adresse = adresse;
    }

    
    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }


    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setprenom(String prenom) { this.prenom = prenom; }
    public void setEmail(String email) { this.email = email; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
}


