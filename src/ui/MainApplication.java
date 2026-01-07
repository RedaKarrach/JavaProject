package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import dao.ProduitDAO;
import dao.VenteDAO;
import dao.UtilisateurDAO;
import model.Produit;
import model.Vente;
import model.Utilisateur;
import model.Admin;
import model.Pharmacien;
import utils.CSVManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class MainApplication {

    private ProduitDAO produitDAO = new ProduitDAO();
    private VenteDAO venteDAO = new VenteDAO();
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private CSVManager csvManager;
    private String currentUser;
    private String currentRole;

    public MainApplication(String username, String role) {
        this.currentUser = username;
        this.currentRole = role;
        this.csvManager = new CSVManager(produitDAO, venteDAO, utilisateurDAO);
    }

    public void start(Stage primaryStage) {
        primaryStage.setTitle("Gestion Pharmacie - Connecté: " + currentUser + " (" + currentRole + ")");

        // Create main layout with header
        BorderPane mainLayout = new BorderPane();

        // Header
        HBox header = createHeader(primaryStage);
        mainLayout.setTop(header);

        // Tabs
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-font-size: 14px;");

        Tab produitsTab = new Tab("📦 Produits", createProduitsTab());
        Tab ventesTab = new Tab("💰 Ventes", createVentesTab());
        Tab utilisateursTab = new Tab("👥 Utilisateurs", createUtilisateursTab());
        Tab csvTab = new Tab("📄 Gestion CSV", createCSVTab());

        tabPane.getTabs().addAll(produitsTab, ventesTab, utilisateursTab, csvTab);

        mainLayout.setCenter(tabPane);

        Scene scene = new Scene(mainLayout, 1400, 850);

        // Add CSS stylesheet
        try {
            scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS stylesheet not found, using default styles");
        }

        primaryStage.setScene(scene);
        primaryStage.setMaximized(false);
        primaryStage.show();
    }

    private HBox createHeader(Stage primaryStage) {
        HBox header = new HBox(20);
        header.setPadding(new Insets(15, 20, 15, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2); -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");

        Label titleLabel = new Label("🏥 Système de Gestion Pharmacie");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("Utilisateur: " + currentUser + " | Rôle: " + currentRole);
        userLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        userLabel.setTextFill(Color.WHITE);

        Button logoutBtn = new Button("🚪 Déconnexion");
        logoutBtn.setStyle("-fx-background-color: #ffffff; -fx-text-fill: #667eea; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 8 15;");
        logoutBtn.setOnAction(e -> {
            LoginView loginView = new LoginView(primaryStage);
            primaryStage.setScene(loginView.createLoginScene());
        });

        header.getChildren().addAll(titleLabel, spacer, userLabel, logoutBtn);
        return header;
    }

    // ==================== PRODUITS TAB ====================
    private BorderPane createProduitsTab() {
        return ProduitViewWithImages.create(produitDAO);
    }

    // ==================== VENTES TAB ====================
    private BorderPane createVentesTab() {
        return VenteView.create(produitDAO, venteDAO);
    }

    // ==================== UTILISATEURS TAB ====================
    private BorderPane createUtilisateursTab() {
        return UtilisateurView.create(utilisateurDAO);
    }

    // ==================== CSV TAB ====================
    private BorderPane createCSVTab() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(25));
        pane.setStyle("-fx-background-color: #f5f7fa;");

        VBox content = new VBox(25);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);
        content.setMaxWidth(1000);

        // Title with icon
        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("📄 Gestion des Fichiers CSV");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#667eea"));
        titleLabel.getStyleClass().add("label-title");

        titleBox.getChildren().add(titleLabel);

        // Cards container
        VBox cardsContainer = new VBox(20);
        cardsContainer.setPadding(new Insets(10));

        // Produits Card
        VBox prodCard = createCSVCard(
            "📦 Produits",
            "Gérez l'importation et l'exportation des produits",
            "data/produits.csv",
            this::importProduitsCSV,
            this::exportProduitsCSV,
            "#667eea"
        );

        // Ventes Card
        VBox venteCard = createCSVCard(
            "💰 Ventes",
            "Gérez l'importation et l'exportation des ventes",
            "data/ventes.csv",
            this::importVentesCSV,
            this::exportVentesCSV,
            "#28a745"
        );

        // Utilisateurs Card
        VBox userCard = createCSVCard(
            "👥 Utilisateurs",
            "Gérez l'importation et l'exportation des utilisateurs",
            "data/utilisateurs.csv",
            this::importUtilisateursCSV,
            this::exportUtilisateursCSV,
            "#17a2b8"
        );

        cardsContainer.getChildren().addAll(prodCard, venteCard, userCard);

        // Info Box
        VBox infoBox = new VBox(15);
        infoBox.setPadding(new Insets(20));
        infoBox.setStyle(
            "-fx-background-color: #e7f3ff; " +
            "-fx-border-color: #0066cc; " +
            "-fx-border-radius: 10; " +
            "-fx-background-radius: 10; " +
            "-fx-border-width: 2;"
        );
        infoBox.getStyleClass().add("info-box");

        Label infoTitle = new Label("ℹ️ Information");
        infoTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        infoTitle.setTextFill(Color.web("#0066cc"));

        TextArea infoArea = new TextArea();
        infoArea.setPrefHeight(120);
        infoArea.setEditable(false);
        infoArea.setWrapText(true);
        infoArea.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-font-family: 'Segoe UI'; " +
            "-fx-font-size: 13; " +
            "-fx-text-fill: #004085; " +
            "-fx-border-width: 0;"
        );
        infoArea.setText(
            "• IMPORTER: Charge les données depuis les fichiers CSV vers la base de données SQLite\n" +
            "• EXPORTER: Sauvegarde les données de la base SQLite vers les fichiers CSV\n" +
            "• Les fichiers CSV doivent être au format: ID, Nom, Catégorie, Quantité, Prix\n" +
            "• L'import ajoute ou remplace les données existantes avec le même ID\n" +
            "• Assurez-vous que le dossier 'data/' existe avant d'exporter"
        );

        infoBox.getChildren().addAll(infoTitle, infoArea);

        content.getChildren().addAll(titleBox, cardsContainer, infoBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        pane.setCenter(scrollPane);

        return pane;
    }

    private VBox createCSVCard(String title, String description, String filePath,
                                Runnable importAction, Runnable exportAction, String accentColor) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25));
        card.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 3);"
        );
        card.getStyleClass().add("card");

        // Header
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web(accentColor));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label pathLabel = new Label("📁 " + filePath);
        pathLabel.setFont(Font.font("Arial", 11));
        pathLabel.setTextFill(Color.web("#6c757d"));

        header.getChildren().addAll(titleLabel, spacer, pathLabel);

        // Description
        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("Arial", 13));
        descLabel.setTextFill(Color.web("#6c757d"));
        descLabel.setWrapText(true);

        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button importBtn = new Button("⬇ Importer CSV");
        importBtn.setPrefWidth(180);
        importBtn.setPrefHeight(40);
        importBtn.setStyle(
            "-fx-background-color: #28a745; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );
        importBtn.getStyleClass().add("button-success");
        importBtn.setOnAction(e -> importAction.run());

        Button exportBtn = new Button("⬆ Exporter CSV");
        exportBtn.setPrefWidth(180);
        exportBtn.setPrefHeight(40);
        exportBtn.setStyle(
            "-fx-background-color: #007bff; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );
        exportBtn.getStyleClass().add("button-info");
        exportBtn.setOnAction(e -> exportAction.run());

        Button statsBtn = new Button("📊 Statistiques");
        statsBtn.setPrefWidth(150);
        statsBtn.setPrefHeight(40);
        statsBtn.setStyle(
            "-fx-background-color: #6c757d; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);"
        );
        statsBtn.getStyleClass().add("button-secondary");
        statsBtn.setOnAction(e -> afficherStatistiquesCSV(filePath));

        buttonBox.getChildren().addAll(importBtn, exportBtn, statsBtn);

        card.getChildren().addAll(header, descLabel, new Separator(), buttonBox);

        return card;
    }

    private void importProduitsCSV() {
        try {
            int count = csvManager.importerProduits("data/produits.csv");
            showSuccessAlert("Import Réussi",
                "Produits importés avec succès",
                count + " produit(s) ont été importés de data/produits.csv vers la base de données.");
        } catch (Exception e) {
            showErrorAlert("Erreur d'Import",
                "Impossible d'importer les produits",
                "Erreur: " + e.getMessage());
        }
    }

    private void exportProduitsCSV() {
        try {
            int count = csvManager.exporterProduits("data/produits.csv");
            showSuccessAlert("Export Réussi",
                "Produits exportés avec succès",
                count + " produit(s) ont été exportés vers data/produits.csv.");
        } catch (Exception e) {
            showErrorAlert("Erreur d'Export",
                "Impossible d'exporter les produits",
                "Erreur: " + e.getMessage());
        }
    }

    private void importVentesCSV() {
        try {
            int count = csvManager.importerVentes("data/ventes.csv");
            showSuccessAlert("Import Réussi",
                "Ventes importées avec succès",
                count + " vente(s) ont été importées de data/ventes.csv vers la base de données.");
        } catch (Exception e) {
            showErrorAlert("Erreur d'Import",
                "Impossible d'importer les ventes",
                "Erreur: " + e.getMessage());
        }
    }

    private void exportVentesCSV() {
        try {
            int count = csvManager.exporterVentes("data/ventes.csv");
            showSuccessAlert("Export Réussi",
                "Ventes exportées avec succès",
                count + " vente(s) ont été exportées vers data/ventes.csv.");
        } catch (Exception e) {
            showErrorAlert("Erreur d'Export",
                "Impossible d'exporter les ventes",
                "Erreur: " + e.getMessage());
        }
    }

    private void importUtilisateursCSV() {
        try {
            int count = csvManager.importerUtilisateurs("data/utilisateurs.csv");
            showSuccessAlert("Import Réussi",
                "Utilisateurs importés avec succès",
                count + " utilisateur(s) ont été importés de data/utilisateurs.csv vers la base de données.");
        } catch (Exception e) {
            showErrorAlert("Erreur d'Import",
                "Impossible d'importer les utilisateurs",
                "Erreur: " + e.getMessage());
        }
    }

    private void exportUtilisateursCSV() {
        try {
            int count = csvManager.exporterUtilisateurs("data/utilisateurs.csv");
            showSuccessAlert("Export Réussi",
                "Utilisateurs exportés avec succès",
                count + " utilisateur(s) ont été exportés vers data/utilisateurs.csv.");
        } catch (Exception e) {
            showErrorAlert("Erreur d'Export",
                "Impossible d'exporter les utilisateurs",
                "Erreur: " + e.getMessage());
        }
    }

    private void afficherStatistiquesCSV(String filePath) {
        String stats = csvManager.getStatistiquesCSV(filePath);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Statistiques CSV");
        alert.setHeaderText("Informations sur " + filePath);
        alert.setContentText(stats);

        // Style the alert
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13;");

        alert.showAndWait();
    }

    private void showSuccessAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText("✅ " + header);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
            "-fx-font-family: 'Segoe UI'; " +
            "-fx-font-size: 13; " +
            "-fx-background-color: #d4edda; " +
            "-fx-border-color: #28a745;"
        );

        alert.showAndWait();
    }

    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("❌ " + header);
        alert.setContentText(content);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle(
            "-fx-font-family: 'Segoe UI'; " +
            "-fx-font-size: 13; " +
            "-fx-background-color: #f8d7da; " +
            "-fx-border-color: #dc3545;"
        );

        alert.showAndWait();
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

