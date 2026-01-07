package database;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:pharmacie.db";
    private static Connection connection = null;

    // Creer et configurer la base de donnees
    public static void initialiserBDD() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            System.out.println("Connexion a la base de donnees etablie");
            creerTables();
        } catch (SQLException e) {
            System.err.println("Erreur connexion BDD: " + e.getMessage());
        }
    }

    // Creer les tables
    private static void creerTables() {
        String[] tables = {
                // Table Produits
                """
            CREATE TABLE IF NOT EXISTS produits (
                id TEXT PRIMARY KEY,
                nom TEXT NOT NULL,
                categorie TEXT NOT NULL,
                quantite INTEGER NOT NULL,
                prix REAL NOT NULL,
                image_path TEXT DEFAULT 'images/default.png'
            )
            """,

                // Table Utilisateurs
                """
            CREATE TABLE IF NOT EXISTS utilisateurs (
                id TEXT PRIMARY KEY,
                nom TEXT NOT NULL,
                role TEXT NOT NULL
            )
            """,

                // Table Ventes
                """
            CREATE TABLE IF NOT EXISTS ventes (
                id TEXT PRIMARY KEY,
                produit_id TEXT NOT NULL,
                quantite INTEGER NOT NULL,
                total REAL NOT NULL,
                date TEXT NOT NULL,
                FOREIGN KEY (produit_id) REFERENCES produits(id)
            )
            """
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : tables) {
                stmt.execute(sql);
            }
            System.out.println("Tables creees avec succes");
        } catch (SQLException e) {
            System.err.println("Erreur creation tables: " + e.getMessage());
        }
    }

    // Obtenir la connexion
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL);
            }
        } catch (SQLException e) {
            System.err.println("Erreur recuperation connexion: " + e.getMessage());
        }
        return connection;
    }

    // Fermer la connexion
    public static void fermerConnexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connexion a la base de donnees fermee");
            }
        } catch (SQLException e) {
            System.err.println("Erreur fermeture connexion: " + e.getMessage());
        }
    }

    // Tester la connexion
    public static boolean testerConnexion() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // Purge all tables (used by tests to avoid PK collisions)
    public static void purgerDonneesTest() {
        try (Statement stmt = getConnection().createStatement()) {
            stmt.executeUpdate("DELETE FROM ventes");
            stmt.executeUpdate("DELETE FROM utilisateurs");
            stmt.executeUpdate("DELETE FROM produits");
            System.out.println("Données de test purgées");
        } catch (SQLException e) {
            System.err.println("Erreur purge données: " + e.getMessage());
        }
    }
}