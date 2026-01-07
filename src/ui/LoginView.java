package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import dao.UtilisateurDAO;
import model.Utilisateur;

public class LoginView {

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private Stage primaryStage;

    public LoginView(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public Scene createLoginScene() {
        // Main container
        VBox mainContainer = new VBox(20);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");

        // Login card
        VBox loginCard = new VBox(25);
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPadding(new Insets(40));
        loginCard.setMaxWidth(450);
        loginCard.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 15; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);"
        );

        // Title
        Label titleLabel = new Label("🏥 Gestion Pharmacie");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#667eea"));

        Label subtitleLabel = new Label("Connexion Administrateur");
        subtitleLabel.setFont(Font.font("Arial", 14));
        subtitleLabel.setTextFill(Color.web("#666666"));

        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.getChildren().addAll(titleLabel, subtitleLabel);

        // Form
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(20);
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setPadding(new Insets(20, 0, 20, 0));

        // Username field
        Label userLabel = new Label("Nom d'utilisateur:");
        userLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Entrez votre nom");
        usernameField.setPrefWidth(300);
        usernameField.setStyle(
            "-fx-padding: 12; " +
            "-fx-font-size: 13; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #dddddd; " +
            "-fx-border-radius: 8;"
        );

        // Password field
        Label passLabel = new Label("Mot de passe:");
        passLabel.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 13));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Entrez votre mot de passe");
        passwordField.setPrefWidth(300);
        passwordField.setStyle(
            "-fx-padding: 12; " +
            "-fx-font-size: 13; " +
            "-fx-background-radius: 8; " +
            "-fx-border-color: #dddddd; " +
            "-fx-border-radius: 8;"
        );

        formGrid.add(userLabel, 0, 0);
        formGrid.add(usernameField, 0, 1);
        formGrid.add(passLabel, 0, 2);
        formGrid.add(passwordField, 0, 3);

        // Error label
        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setFont(Font.font("Arial", 12));
        errorLabel.setVisible(false);

        // Buttons
        Button loginButton = new Button("Se connecter");
        loginButton.setPrefWidth(300);
        loginButton.setPrefHeight(45);
        loginButton.setStyle(
            "-fx-background-color: #667eea; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 15; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        );

        loginButton.setOnMouseEntered(e -> loginButton.setStyle(
            "-fx-background-color: #5568d3; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 15; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        ));

        loginButton.setOnMouseExited(e -> loginButton.setStyle(
            "-fx-background-color: #667eea; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 15; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 8; " +
            "-fx-cursor: hand;"
        ));

        Button helpButton = new Button("ℹ️ Aide Connexion");
        helpButton.setPrefWidth(300);
        helpButton.setPrefHeight(40);
        helpButton.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: #667eea; " +
            "-fx-font-size: 13; " +
            "-fx-border-color: #667eea; " +
            "-fx-border-width: 2; " +
            "-fx-background-radius: 8; " +
            "-fx-border-radius: 8; " +
            "-fx-cursor: hand;"
        );

        helpButton.setOnMouseEntered(e -> helpButton.setStyle(
            "-fx-background-color: #f0f0f0; " +
            "-fx-text-fill: #667eea; " +
            "-fx-font-size: 13; " +
            "-fx-border-color: #667eea; " +
            "-fx-border-width: 2; " +
            "-fx-background-radius: 8; " +
            "-fx-border-radius: 8; " +
            "-fx-cursor: hand;"
        ));

        helpButton.setOnMouseExited(e -> helpButton.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: #667eea; " +
            "-fx-font-size: 13; " +
            "-fx-border-color: #667eea; " +
            "-fx-border-width: 2; " +
            "-fx-background-radius: 8; " +
            "-fx-border-radius: 8; " +
            "-fx-cursor: hand;"
        ));

        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(errorLabel, loginButton, helpButton);

        // Event handlers
        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                errorLabel.setText("⚠ Veuillez remplir tous les champs");
                errorLabel.setVisible(true);
                return;
            }

            // Verify user exists and is ADMIN
            Utilisateur user = utilisateurDAO.obtenirParNom(username);

            if (user != null && "ADMIN".equals(user.getRole())) {
                // Login successful - Admin access granted
                showMainApplication(username, "ADMIN");
            } else {
                errorLabel.setText("❌ Accès refusé: Seuls les administrateurs peuvent se connecter");
                errorLabel.setVisible(true);
            }
        });

        helpButton.setOnAction(e -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Information");
            info.setHeaderText("Compte Admin Requis");
            info.setContentText("ℹ️ Seuls les administrateurs peuvent accéder au système.\n\nCompte par défaut:\nNom d'utilisateur: reda\nMot de passe: (aucun requis pour cette démo)");
            info.showAndWait();
        });

        // Allow Enter key to login
        passwordField.setOnAction(e -> loginButton.fire());

        // Assemble the card
        loginCard.getChildren().addAll(titleBox, formGrid, buttonBox);
        mainContainer.getChildren().add(loginCard);

        // Info footer
        Label infoLabel = new Label("🔒 Accès réservé aux administrateurs uniquement");
        infoLabel.setTextFill(Color.WHITE);
        infoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        mainContainer.getChildren().add(infoLabel);

        Scene scene = new Scene(mainContainer, 900, 650);
        return scene;
    }

    private void showMainApplication(String username, String role) {
        MainApplication mainApp = new MainApplication(username, role);
        mainApp.start(primaryStage);
    }
}

