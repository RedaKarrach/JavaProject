package utils;

import dao.ProduitDAO;
import dao.VenteDAO;
import dao.UtilisateurDAO;
import model.Produit;
import model.Vente;
import model.Utilisateur;
import model.Admin;
import model.Pharmacien;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVManager {

    private ProduitDAO produitDAO;
    private VenteDAO venteDAO;
    private UtilisateurDAO utilisateurDAO;

    public CSVManager(ProduitDAO produitDAO, VenteDAO venteDAO, UtilisateurDAO utilisateurDAO) {
        this.produitDAO = produitDAO;
        this.venteDAO = venteDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    // ==================== PRODUITS ====================

    public int importerProduits(String csvPath) throws IOException {
        List<String[]> rows = CSVUtils.readCSV(csvPath);
        int count = 0;

        for (String[] row : rows) {
            if (row.length < 5) continue;

            try {
                String id = row[0].trim();
                String nom = row[1].trim();
                String categorie = row[2].trim();
                int quantite = Integer.parseInt(row[3].trim());
                double prix = Double.parseDouble(row[4].trim());
                String imagePath = row.length > 5 ? row[5].trim() : "images/default.png";

                Produit produit = new Produit(id, nom, categorie, quantite, prix, imagePath);
                if (produitDAO.ajouter(produit)) {
                    count++;
                }
            } catch (NumberFormatException e) {
                System.err.println("Erreur format ligne produit: " + String.join(",", row));
            }
        }

        return count;
    }

    public int exporterProduits(String csvPath) throws IOException {
        List<Produit> produits = produitDAO.obtenirTous();
        List<String[]> rows = new ArrayList<>();

        for (Produit p : produits) {
            rows.add(new String[]{
                p.getId(),
                p.getNom(),
                p.getCategorie(),
                String.valueOf(p.getQuantite()),
                String.valueOf(p.getPrix()),
                p.getImagePath()
            });
        }

        CSVUtils.writeCSV(csvPath, rows);
        return produits.size();
    }

    // ==================== VENTES ====================

    public int importerVentes(String csvPath) throws IOException {
        List<String[]> rows = CSVUtils.readCSV(csvPath);
        int count = 0;

        for (String[] row : rows) {
            if (row.length < 5) continue;

            try {
                String id = row[0].trim();
                String produitId = row[1].trim();
                int quantite = Integer.parseInt(row[2].trim());
                double total = Double.parseDouble(row[3].trim());
                String dateStr = row[4].trim();

                // Parse LocalDateTime from string
                java.time.LocalDateTime date;
                try {
                    date = java.time.LocalDateTime.parse(dateStr);
                } catch (Exception e) {
                    // If parsing fails, use current date
                    date = java.time.LocalDateTime.now();
                }

                Vente vente = new Vente(id, produitId, quantite, total, date);
                if (venteDAO.enregistrer(vente)) {
                    count++;
                }
            } catch (NumberFormatException e) {
                System.err.println("Erreur format ligne vente: " + String.join(",", row));
            }
        }

        return count;
    }

    public int exporterVentes(String csvPath) throws IOException {
        List<Vente> ventes = venteDAO.obtenirTous();
        List<String[]> rows = new ArrayList<>();

        for (Vente v : ventes) {
            rows.add(new String[]{
                v.getId(),
                v.getProduitId(),
                String.valueOf(v.getQuantite()),
                String.valueOf(v.getTotal()),
                v.getDate().toString()
            });
        }

        CSVUtils.writeCSV(csvPath, rows);
        return ventes.size();
    }

    // ==================== UTILISATEURS ====================

    public int importerUtilisateurs(String csvPath) throws IOException {
        List<String[]> rows = CSVUtils.readCSV(csvPath);
        int count = 0;

        for (String[] row : rows) {
            if (row.length < 3) continue;

            try {
                String id = row[0].trim();
                String nom = row[1].trim();
                String role = row[2].trim();

                Utilisateur utilisateur;
                if ("ADMIN".equals(role)) {
                    utilisateur = new Admin(id, nom);
                } else if ("PHARMACIEN".equals(role)) {
                    utilisateur = new Pharmacien(id, nom);
                } else {
                    utilisateur = new Utilisateur(id, nom, role);
                }

                if (utilisateurDAO.ajouter(utilisateur)) {
                    count++;
                }
            } catch (Exception e) {
                System.err.println("Erreur format ligne utilisateur: " + String.join(",", row));
            }
        }

        return count;
    }

    public int exporterUtilisateurs(String csvPath) throws IOException {
        List<Utilisateur> utilisateurs = utilisateurDAO.obtenirTous();
        List<String[]> rows = new ArrayList<>();

        for (Utilisateur u : utilisateurs) {
            rows.add(new String[]{
                u.getId(),
                u.getNom(),
                u.getRole()
            });
        }

        CSVUtils.writeCSV(csvPath, rows);
        return utilisateurs.size();
    }

    // ==================== VALIDATION ====================

    public boolean validerFichierCSV(String csvPath) {
        try {
            List<String[]> rows = CSVUtils.readCSV(csvPath);
            return rows != null && !rows.isEmpty();
        } catch (IOException e) {
            return false;
        }
    }

    public String getStatistiquesCSV(String csvPath) {
        try {
            List<String[]> rows = CSVUtils.readCSV(csvPath);
            int totalRows = rows.size();
            int validRows = 0;

            for (String[] row : rows) {
                if (row.length > 0 && !row[0].trim().isEmpty()) {
                    validRows++;
                }
            }

            return String.format("Total: %d lignes | Valides: %d | Invalides: %d",
                totalRows, validRows, totalRows - validRows);
        } catch (IOException e) {
            return "Erreur de lecture du fichier";
        }
    }
}

