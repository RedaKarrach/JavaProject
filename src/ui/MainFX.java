package ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import dao.ProduitDAO;
import dao.VenteDAO;
import dao.UtilisateurDAO;
import database.DatabaseManager;
import model.Produit;
import model.Vente;
import model.Utilisateur;
import model.Admin;
import model.Pharmacien;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MainFX extends Application {

    private ProduitDAO produitDAO = new ProduitDAO();
    private VenteDAO venteDAO = new VenteDAO();
    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    public void start(Stage primaryStage) {
        // Initialize database
        DatabaseManager.initialiserBDD();

        // Create default admin account "reda" if not exists
        createDefaultAdminAccount();

        primaryStage.setTitle("Gestion Pharmacie - Connexion");

        // Show login screen
        LoginView loginView = new LoginView(primaryStage);
        Scene loginScene = loginView.createLoginScene();
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    private void createDefaultAdminAccount() {
        // Check if admin "reda" already exists
        Utilisateur existingAdmin = utilisateurDAO.obtenirParNom("reda");
        if (existingAdmin == null) {
            // Create admin account
            Admin adminReda = new Admin("ADMIN001", "reda");
            utilisateurDAO.ajouter(adminReda);
            System.out.println("✅ Compte admin 'reda' créé avec succès");
        } else {
            System.out.println("ℹ️ Compte admin 'reda' existe déjà");
        }
    }

    // ==================== PRODUITS TAB ====================
    private BorderPane createProduitsTab() {
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(15));

        // Table
        TableView<Produit> table = new TableView<>();

        TableColumn<Produit, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(80);

        TableColumn<Produit, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(200);

        TableColumn<Produit, String> catCol = new TableColumn<>("Catégorie");
        catCol.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        catCol.setPrefWidth(150);

        TableColumn<Produit, Integer> qtyCol = new TableColumn<>("Quantité");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        qtyCol.setPrefWidth(100);

        TableColumn<Produit, Double> prixCol = new TableColumn<>("Prix (DH)");
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prix"));
        prixCol.setPrefWidth(100);

        table.getColumns().addAll(idCol, nomCol, catCol, qtyCol, prixCol);

        // Load data
        refreshProduitsTable(table);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        TextField idField = new TextField();
        idField.setPromptText("ID auto");
        idField.setDisable(true);

        TextField nomField = new TextField();
        nomField.setPromptText("Nom du produit");

        TextField catField = new TextField();
        catField.setPromptText("Catégorie");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantité");

        TextField prixField = new TextField();
        prixField.setPromptText("Prix");

        Button addBtn = new Button("Ajouter Produit");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button updateBtn = new Button("Modifier");
        updateBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Button clearBtn = new Button("Effacer");

        form.add(new Label("ID:"), 0, 0);
        form.add(idField, 1, 0);
        form.add(new Label("Nom:"), 0, 1);
        form.add(nomField, 1, 1);
        form.add(new Label("Catégorie:"), 0, 2);
        form.add(catField, 1, 2);
        form.add(new Label("Quantité:"), 0, 3);
        form.add(qtyField, 1, 3);
        form.add(new Label("Prix:"), 0, 4);
        form.add(prixField, 1, 4);

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn);
        form.add(buttons, 0, 5, 2, 1);

        // Event handlers
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                idField.setText(newVal.getId());
                nomField.setText(newVal.getNom());
                catField.setText(newVal.getCategorie());
                qtyField.setText(String.valueOf(newVal.getQuantite()));
                prixField.setText(String.valueOf(newVal.getPrix()));
            }
        });

        addBtn.setOnAction(e -> {
            try {
                String id = "P" + UUID.randomUUID().toString().substring(0, 8);
                String nom = nomField.getText();
                String cat = catField.getText();
                int qty = Integer.parseInt(qtyField.getText());
                double prix = Double.parseDouble(prixField.getText());

                Produit p = new Produit(id, nom, cat, qty, prix);
                if (produitDAO.ajouter(p)) {
                    showAlert("Succès", "Produit ajouté avec succès!", Alert.AlertType.INFORMATION);
                    refreshProduitsTable(table);
                    clearForm(idField, nomField, catField, qtyField, prixField);
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Vérifiez les données: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        updateBtn.setOnAction(e -> {
            try {
                String id = idField.getText();
                String nom = nomField.getText();
                String cat = catField.getText();
                int qty = Integer.parseInt(qtyField.getText());
                double prix = Double.parseDouble(prixField.getText());

                Produit p = new Produit(id, nom, cat, qty, prix);
                if (produitDAO.mettreAJour(p)) {
                    showAlert("Succès", "Produit modifié avec succès!", Alert.AlertType.INFORMATION);
                    refreshProduitsTable(table);
                    clearForm(idField, nomField, catField, qtyField, prixField);
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Vérifiez les données: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        deleteBtn.setOnAction(e -> {
            String id = idField.getText();
            if (!id.isEmpty()) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce produit?", ButtonType.YES, ButtonType.NO);
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.YES) {
                        if (produitDAO.supprimer(id)) {
                            showAlert("Succès", "Produit supprimé!", Alert.AlertType.INFORMATION);
                            refreshProduitsTable(table);
                            clearForm(idField, nomField, catField, qtyField, prixField);
                        }
                    }
                });
            }
        });

        clearBtn.setOnAction(e -> clearForm(idField, nomField, catField, qtyField, prixField));

        borderPane.setCenter(table);
        borderPane.setRight(form);

        return borderPane;
    }

    // ==================== VENTES TAB ====================
    private BorderPane createVentesTab() {
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(15));

        // Table
        TableView<Vente> table = new TableView<>();

        TableColumn<Vente, String> idCol = new TableColumn<>("ID Vente");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(120);

        TableColumn<Vente, String> prodCol = new TableColumn<>("ID Produit");
        prodCol.setCellValueFactory(new PropertyValueFactory<>("produitId"));
        prodCol.setPrefWidth(120);

        TableColumn<Vente, Integer> qtyCol = new TableColumn<>("Quantité");
        qtyCol.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        qtyCol.setPrefWidth(100);

        TableColumn<Vente, Double> totalCol = new TableColumn<>("Total (DH)");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("total"));
        totalCol.setPrefWidth(100);

        TableColumn<Vente, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setPrefWidth(200);

        table.getColumns().addAll(idCol, prodCol, qtyCol, totalCol, dateCol);

        // Load data
        refreshVentesTable(table);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        ComboBox<String> produitCombo = new ComboBox<>();
        List<Produit> produits = produitDAO.obtenirTous();
        for (Produit p : produits) {
            produitCombo.getItems().add(p.getId() + " - " + p.getNom());
        }
        produitCombo.setPromptText("Sélectionner produit");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantité");

        Label totalLabel = new Label("Total: 0.00 DH");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        Button calculBtn = new Button("Calculer Total");
        Button venteBtn = new Button("Enregistrer Vente");
        venteBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button refreshBtn = new Button("Actualiser");

        form.add(new Label("Produit:"), 0, 0);
        form.add(produitCombo, 1, 0);
        form.add(new Label("Quantité:"), 0, 1);
        form.add(qtyField, 1, 1);
        form.add(calculBtn, 0, 2, 2, 1);
        form.add(totalLabel, 0, 3, 2, 1);

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(venteBtn, refreshBtn);
        form.add(buttons, 0, 4, 2, 1);

        // Event handlers
        calculBtn.setOnAction(e -> {
            try {
                String selected = produitCombo.getValue();
                if (selected != null) {
                    String prodId = selected.split(" - ")[0];
                    Produit p = produitDAO.obtenirParId(prodId);
                    if (p != null) {
                        int qty = Integer.parseInt(qtyField.getText());
                        double total = p.getPrix() * qty;
                        totalLabel.setText("Total: " + total + " DH");
                    }
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Vérifiez la quantité", Alert.AlertType.ERROR);
            }
        });

        venteBtn.setOnAction(e -> {
            try {
                String selected = produitCombo.getValue();
                if (selected != null) {
                    String prodId = selected.split(" - ")[0];
                    Produit p = produitDAO.obtenirParId(prodId);
                    if (p != null) {
                        int qty = Integer.parseInt(qtyField.getText());

                        if (qty > p.getQuantite()) {
                            showAlert("Erreur", "Stock insuffisant! Stock actuel: " + p.getQuantite(), Alert.AlertType.ERROR);
                            return;
                        }

                        double total = p.getPrix() * qty;
                        String venteId = "V" + UUID.randomUUID().toString().substring(0, 8);

                        Vente v = new Vente(venteId, prodId, qty, total);
                        if (venteDAO.enregistrer(v)) {
                            // Update stock
                            p.setQuantite(p.getQuantite() - qty);
                            produitDAO.mettreAJour(p);

                            showAlert("Succès", "Vente enregistrée! Total: " + total + " DH", Alert.AlertType.INFORMATION);
                            refreshVentesTable(table);
                            qtyField.clear();
                            totalLabel.setText("Total: 0.00 DH");
                            produitCombo.setValue(null);
                        }
                    }
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Erreur lors de la vente: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        refreshBtn.setOnAction(e -> {
            refreshVentesTable(table);
            produitCombo.getItems().clear();
            List<Produit> prods = produitDAO.obtenirTous();
            for (Produit p : prods) {
                produitCombo.getItems().add(p.getId() + " - " + p.getNom());
            }
        });

        borderPane.setCenter(table);
        borderPane.setRight(form);

        return borderPane;
    }

    // ==================== UTILISATEURS TAB ====================
    private BorderPane createUtilisateursTab() {
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(15));

        // Table
        TableView<Utilisateur> table = new TableView<>();

        TableColumn<Utilisateur, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(150);

        TableColumn<Utilisateur, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(new PropertyValueFactory<>("nom"));
        nomCol.setPrefWidth(250);

        TableColumn<Utilisateur, String> roleCol = new TableColumn<>("Rôle");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(150);

        table.getColumns().addAll(idCol, nomCol, roleCol);

        // Load data
        refreshUtilisateursTable(table);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        TextField idField = new TextField();
        idField.setPromptText("ID auto");
        idField.setDisable(true);

        TextField nomField = new TextField();
        nomField.setPromptText("Nom");

        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("ADMIN", "PHARMACIEN");
        roleCombo.setPromptText("Sélectionner rôle");

        Button addBtn = new Button("Ajouter Utilisateur");
        addBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

        Button updateBtn = new Button("Modifier");
        updateBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        Button deleteBtn = new Button("Supprimer");
        deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        Button clearBtn = new Button("Effacer");

        form.add(new Label("ID:"), 0, 0);
        form.add(idField, 1, 0);
        form.add(new Label("Nom:"), 0, 1);
        form.add(nomField, 1, 1);
        form.add(new Label("Rôle:"), 0, 2);
        form.add(roleCombo, 1, 2);

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(addBtn, updateBtn, deleteBtn, clearBtn);
        form.add(buttons, 0, 3, 2, 1);

        // Event handlers
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                idField.setText(newVal.getId());
                nomField.setText(newVal.getNom());
                roleCombo.setValue(newVal.getRole());
            }
        });

        addBtn.setOnAction(e -> {
            try {
                String id = "U" + UUID.randomUUID().toString().substring(0, 8);
                String nom = nomField.getText();
                String role = roleCombo.getValue();

                if (nom.isEmpty() || role == null) {
                    showAlert("Erreur", "Remplissez tous les champs!", Alert.AlertType.ERROR);
                    return;
                }

                Utilisateur u;
                if ("ADMIN".equals(role)) {
                    u = new Admin(id, nom);
                } else if ("PHARMACIEN".equals(role)) {
                    u = new Pharmacien(id, nom);
                } else {
                    u = new Utilisateur(id, nom, role);
                }

                if (utilisateurDAO.ajouter(u)) {
                    showAlert("Succès", "Utilisateur ajouté avec succès!", Alert.AlertType.INFORMATION);
                    refreshUtilisateursTable(table);
                    clearForm(idField, nomField);
                    roleCombo.setValue(null);
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Erreur: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        updateBtn.setOnAction(e -> {
            try {
                String id = idField.getText();
                String nom = nomField.getText();
                String role = roleCombo.getValue();

                Utilisateur u;
                if ("ADMIN".equals(role)) {
                    u = new Admin(id, nom);
                } else if ("PHARMACIEN".equals(role)) {
                    u = new Pharmacien(id, nom);
                } else {
                    u = new Utilisateur(id, nom, role);
                }

                if (utilisateurDAO.mettreAJour(u)) {
                    showAlert("Succès", "Utilisateur modifié!", Alert.AlertType.INFORMATION);
                    refreshUtilisateursTable(table);
                    clearForm(idField, nomField);
                    roleCombo.setValue(null);
                }
            } catch (Exception ex) {
                showAlert("Erreur", "Erreur: " + ex.getMessage(), Alert.AlertType.ERROR);
            }
        });

        deleteBtn.setOnAction(e -> {
            String id = idField.getText();
            if (!id.isEmpty()) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cet utilisateur?", ButtonType.YES, ButtonType.NO);
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.YES) {
                        if (utilisateurDAO.supprimer(id)) {
                            showAlert("Succès", "Utilisateur supprimé!", Alert.AlertType.INFORMATION);
                            refreshUtilisateursTable(table);
                            clearForm(idField, nomField);
                            roleCombo.setValue(null);
                        }
                    }
                });
            }
        });

        clearBtn.setOnAction(e -> {
            clearForm(idField, nomField);
            roleCombo.setValue(null);
        });

        borderPane.setCenter(table);
        borderPane.setRight(form);

        return borderPane;
    }

    // ==================== HELPER METHODS ====================
    private void refreshProduitsTable(TableView<Produit> table) {
        table.getItems().clear();
        table.getItems().addAll(produitDAO.obtenirTous());
    }

    private void refreshVentesTable(TableView<Vente> table) {
        table.getItems().clear();
        table.getItems().addAll(venteDAO.obtenirTous());
    }

    private void refreshUtilisateursTable(TableView<Utilisateur> table) {
        table.getItems().clear();
        table.getItems().addAll(utilisateurDAO.obtenirTous());
    }

    private void clearForm(TextField... fields) {
        for (TextField field : fields) {
            if (!field.isDisable()) {
                field.clear();
            }
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
