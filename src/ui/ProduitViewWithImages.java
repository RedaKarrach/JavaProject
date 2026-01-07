package ui;

import dao.ProduitDAO;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import model.Produit;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class ProduitViewWithImages {

    private static ImageView previewImageView;
    private static String selectedImagePath = "images/default.png";

    public static BorderPane create(ProduitDAO produitDAO) {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(20));
        pane.setStyle("-fx-background-color: #f5f7fa;");

        // Table
        TableView<Produit> table = buildTable(produitDAO);

        // Form with image
        VBox form = buildFormWithImage(produitDAO, table);
        form.setPadding(new Insets(15));
        form.setSpacing(12);
        form.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 15, 0, 0, 3);"
        );
        form.setMaxWidth(350);

        pane.setCenter(table);
        pane.setRight(form);

        return pane;
    }

    private static TableView<Produit> buildTable(ProduitDAO produitDAO) {
        TableView<Produit> table = new TableView<>();
        table.setItems(FXCollections.observableArrayList(produitDAO.obtenirTous()));
        table.getStyleClass().add("table-view");

        // Image column
        TableColumn<Produit, Void> imageCol = new TableColumn<>("Image");
        imageCol.setPrefWidth(80);
        imageCol.setCellFactory(param -> new TableCell<>() {
            private final ImageView imageView = new ImageView();
            {
                imageView.setFitHeight(50);
                imageView.setFitWidth(50);
                imageView.setPreserveRatio(true);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Produit produit = getTableView().getItems().get(getIndex());
                    try {
                        File imageFile = new File(produit.getImagePath());
                        if (imageFile.exists()) {
                            imageView.setImage(new Image(imageFile.toURI().toString()));
                        } else {
                            imageView.setImage(new Image(getClass().getResourceAsStream("/images/default.png")));
                        }
                    } catch (Exception e) {
                        imageView.setImage(null);
                    }
                    setGraphic(imageView);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        TableColumn<Produit, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getId()));
        idCol.setPrefWidth(80);

        TableColumn<Produit, String> nomCol = new TableColumn<>("Nom");
        nomCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getNom()));
        nomCol.setPrefWidth(180);

        TableColumn<Produit, String> catCol = new TableColumn<>("Catégorie");
        catCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCategorie()));
        catCol.setPrefWidth(150);

        TableColumn<Produit, Integer> qtyCol = new TableColumn<>("Quantité");
        qtyCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getQuantite()).asObject());
        qtyCol.setPrefWidth(100);

        TableColumn<Produit, Double> prixCol = new TableColumn<>("Prix (DH)");
        prixCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getPrix()).asObject());
        prixCol.setPrefWidth(100);

        table.getColumns().addAll(imageCol, idCol, nomCol, catCol, qtyCol, prixCol);
        return table;
    }

    private static VBox buildFormWithImage(ProduitDAO produitDAO, TableView<Produit> table) {
        VBox form = new VBox(15);

        // Title
        Label titleLabel = new Label("📦 Gestion Produits");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web("#667eea"));

        // Image preview
        VBox imageBox = new VBox(10);
        imageBox.setAlignment(Pos.CENTER);
        imageBox.setPadding(new Insets(10));
        imageBox.setStyle(
            "-fx-background-color: #f8f9fa; " +
            "-fx-border-color: #dee2e6; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-border-width: 2;"
        );

        previewImageView = new ImageView();
        previewImageView.setFitHeight(120);
        previewImageView.setFitWidth(120);
        previewImageView.setPreserveRatio(true);
        loadDefaultImage();

        Button chooseImageBtn = new Button("📷 Choisir Image");
        chooseImageBtn.setStyle(
            "-fx-background-color: #17a2b8; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 8 15;"
        );
        chooseImageBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Choisir une image");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File file = fileChooser.showOpenDialog(chooseImageBtn.getScene().getWindow());
            if (file != null) {
                selectedImagePath = copyImageToProject(file);
                previewImageView.setImage(new Image(file.toURI().toString()));
            }
        });

        imageBox.getChildren().addAll(previewImageView, chooseImageBtn);

        // Form fields
        TextField idField = new TextField();
        idField.setPromptText("ID (auto)");

        TextField nomField = new TextField();
        nomField.setPromptText("Nom du produit");

        TextField catField = new TextField();
        catField.setPromptText("Catégorie");

        TextField qtyField = new TextField();
        qtyField.setPromptText("Quantité");

        TextField prixField = new TextField();
        prixField.setPromptText("Prix (DH)");

        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button addBtn = new Button("✅ Ajouter");
        addBtn.getStyleClass().add("button-success");
        addBtn.setPrefWidth(100);
        addBtn.setStyle(
            "-fx-background-color: #28a745; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 10;"
        );
        addBtn.setOnAction(e -> {
            try {
                String id = idField.getText().trim().isEmpty() ?
                    "P" + System.currentTimeMillis() : idField.getText().trim();
                String nom = nomField.getText().trim();
                String cat = catField.getText().trim();
                int qty = Integer.parseInt(qtyField.getText().trim());
                double prix = Double.parseDouble(prixField.getText().trim());

                Produit p = new Produit(id, nom, cat, qty, prix, selectedImagePath);
                if (produitDAO.ajouter(p)) {
                    showAlert("Succès", "Produit ajouté avec succès!", Alert.AlertType.INFORMATION);
                    clearForm(idField, nomField, catField, qtyField, prixField);
                    table.setItems(FXCollections.observableArrayList(produitDAO.obtenirTous()));
                    loadDefaultImage();
                    selectedImagePath = "images/default.png";
                }
            } catch (NumberFormatException ex) {
                showAlert("Erreur", "Vérifiez les champs numériques!", Alert.AlertType.ERROR);
            }
        });

        Button updateBtn = new Button("🔄 Modifier");
        updateBtn.getStyleClass().add("button-info");
        updateBtn.setPrefWidth(100);
        updateBtn.setStyle(
            "-fx-background-color: #17a2b8; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 10;"
        );
        updateBtn.setOnAction(e -> {
            Produit selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    selected.setQuantite(Integer.parseInt(qtyField.getText().trim()));
                    selected.setImagePath(selectedImagePath);
                    if (produitDAO.mettreAJour(selected)) {
                        showAlert("Succès", "Produit modifié!", Alert.AlertType.INFORMATION);
                        table.setItems(FXCollections.observableArrayList(produitDAO.obtenirTous()));
                    }
                } catch (NumberFormatException ex) {
                    showAlert("Erreur", "Quantité invalide!", Alert.AlertType.ERROR);
                }
            }
        });

        Button deleteBtn = new Button("🗑 Supprimer");
        deleteBtn.getStyleClass().add("button-danger");
        deleteBtn.setPrefWidth(100);
        deleteBtn.setStyle(
            "-fx-background-color: #dc3545; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 6; " +
            "-fx-padding: 10;"
        );
        deleteBtn.setOnAction(e -> {
            Produit selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (produitDAO.supprimer(selected.getId())) {
                    showAlert("Succès", "Produit supprimé!", Alert.AlertType.INFORMATION);
                    table.setItems(FXCollections.observableArrayList(produitDAO.obtenirTous()));
                    clearForm(idField, nomField, catField, qtyField, prixField);
                }
            }
        });

        buttonBox.getChildren().addAll(addBtn, updateBtn);

        // Selection handler
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                idField.setText(newVal.getId());
                nomField.setText(newVal.getNom());
                catField.setText(newVal.getCategorie());
                qtyField.setText(String.valueOf(newVal.getQuantite()));
                prixField.setText(String.valueOf(newVal.getPrix()));
                selectedImagePath = newVal.getImagePath();

                // Load image
                try {
                    File imageFile = new File(newVal.getImagePath());
                    if (imageFile.exists()) {
                        previewImageView.setImage(new Image(imageFile.toURI().toString()));
                    } else {
                        loadDefaultImage();
                    }
                } catch (Exception e) {
                    loadDefaultImage();
                }
            }
        });

        form.getChildren().addAll(
            titleLabel,
            new Separator(),
            imageBox,
            new Label("ID:"), idField,
            new Label("Nom:"), nomField,
            new Label("Catégorie:"), catField,
            new Label("Quantité:"), qtyField,
            new Label("Prix (DH):"), prixField,
            new Separator(),
            buttonBox,
            deleteBtn
        );

        return form;
    }

    private static String copyImageToProject(File sourceFile) {
        try {
            // Create images directory if not exists
            Path imagesDir = Paths.get("images");
            if (!Files.exists(imagesDir)) {
                Files.createDirectories(imagesDir);
            }

            // Generate unique filename
            String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
            Path targetPath = imagesDir.resolve(fileName);

            // Copy file
            Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return targetPath.toString();
        } catch (IOException e) {
            System.err.println("Erreur copie image: " + e.getMessage());
            return "images/default.png";
        }
    }

    private static void loadDefaultImage() {
        try {
            File defaultImage = new File("images/default.png");
            if (defaultImage.exists()) {
                previewImageView.setImage(new Image(defaultImage.toURI().toString()));
            } else {
                previewImageView.setImage(null);
            }
        } catch (Exception e) {
            previewImageView.setImage(null);
        }
    }

    private static void clearForm(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
        loadDefaultImage();
    }

    private static void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

