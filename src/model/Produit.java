package model;

public class Produit {
    private String id;
    private String nom;
    private String categorie;
    private int quantite;
    private double prix;
    private String imagePath; // Chemin vers l'image du produit

    public Produit(String id, String nom, String categorie, int quantite, double prix) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.quantite = quantite;
        this.prix = prix;
        this.imagePath = "images/default.png"; // Image par défaut
    }

    public Produit(String id, String nom, String categorie, int quantite, double prix, String imagePath) {
        this.id = id;
        this.nom = nom;
        this.categorie = categorie;
        this.quantite = quantite;
        this.prix = prix;
        this.imagePath = imagePath != null ? imagePath : "images/default.png";
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getCategorie() { return categorie; }
    public int getQuantite() { return quantite; }
    public double getPrix() { return prix; }
    public String getImagePath() { return imagePath; }

    public void setQuantite(int q) { this.quantite = q; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    @Override
    public String toString() {
        return id + "," + nom + "," + categorie + "," + quantite + "," + prix + "," + imagePath;
    }
}
