import database.DatabaseManager;
import dao.ProduitDAO;
import dao.UtilisateurDAO;
import dao.VenteDAO;
import model.Produit;
import model.Utilisateur;
import model.Vente;

import java.util.List;

public class ShowDatabaseContent {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║     CONTENU COMPLET DE LA BASE DE DONNEES            ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        DatabaseManager.initialiserBDD();

        afficherProduits();
        afficherUtilisateurs();
        afficherVentes();

        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║     VERIFICATION TERMINEE - TOUT EST SAUVEGARDE      ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }

    private static void afficherProduits() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│  📦 PRODUITS DANS LA BASE DE DONNEES               │");
        System.out.println("└─────────────────────────────────────────────────────┘");

        ProduitDAO dao = new ProduitDAO();
        List<Produit> produits = dao.obtenirTous();

        if (produits.isEmpty()) {
            System.out.println("   ❌ Aucun produit trouve");
        } else {
            System.out.println("   Total: " + produits.size() + " produits\n");
            System.out.printf("   %-12s %-20s %-15s %-10s %-10s %-30s%n",
                "ID", "NOM", "CATEGORIE", "QUANTITE", "PRIX", "IMAGE");
            System.out.println("   " + "─".repeat(100));

            for (Produit p : produits) {
                System.out.printf("   %-12s %-20s %-15s %-10d %-10.2f %-30s%n",
                    p.getId(),
                    p.getNom(),
                    p.getCategorie(),
                    p.getQuantite(),
                    p.getPrix(),
                    p.getImagePath());
            }
            System.out.println("   ✅ Tous les produits sont sauvegardes!");
        }
        System.out.println();
    }

    private static void afficherUtilisateurs() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│  👥 UTILISATEURS DANS LA BASE DE DONNEES           │");
        System.out.println("└─────────────────────────────────────────────────────┘");

        UtilisateurDAO dao = new UtilisateurDAO();
        List<Utilisateur> utilisateurs = dao.obtenirTous();

        if (utilisateurs.isEmpty()) {
            System.out.println("    Aucun utilisateur trouve");
        } else {
            System.out.println("   Total: " + utilisateurs.size() + " utilisateurs\n");
            System.out.printf("   %-20s %-30s %-15s%n",
                "ID", "NOM", "ROLE");
            System.out.println("   " + "─".repeat(70));

            for (Utilisateur u : utilisateurs) {
                System.out.printf("   %-20s %-30s %-15s%n",
                    u.getId(),
                    u.getNom(),
                    u.getRole());
            }
            System.out.println("   ✅ Tous les utilisateurs sont sauvegardes!");
        }
        System.out.println();
    }

    private static void afficherVentes() {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│  💰 VENTES DANS LA BASE DE DONNEES                 │");
        System.out.println("└─────────────────────────────────────────────────────┘");

        VenteDAO dao = new VenteDAO();
        List<Vente> ventes = dao.obtenirTous();

        if (ventes.isEmpty()) {
            System.out.println("   ❌ Aucune vente trouvee");
        } else {
            System.out.println("   Total: " + ventes.size() + " ventes\n");
            System.out.printf("   %-15s %-15s %-12s %-12s %-25s%n",
                "ID", "PRODUIT_ID", "QUANTITE", "TOTAL", "DATE");
            System.out.println("   " + "─".repeat(80));

            for (Vente v : ventes) {
                System.out.printf("   %-15s %-15s %-12d %-12.2f %-25s%n",
                    v.getId(),
                    v.getProduitId(),
                    v.getQuantite(),
                    v.getTotal(),
                    v.getDate().toString());
            }
            System.out.println("   ✅ Toutes les ventes sont sauvegardees!");
        }
        System.out.println();
    }
}

