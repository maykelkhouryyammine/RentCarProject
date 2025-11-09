package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class CarRentalLogin {

    private Stage stage;

    public CarRentalLogin(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {
        StackPane root = new StackPane();

        // Background image
        ImageView background = new ImageView(
                new Image("C:\\Users\\Administrator\\Desktop\\CarRentalPhotos\\WebDevProjectLoad.jpg")
        );
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(stage.widthProperty());
        background.fitHeightProperty().bind(stage.heightProperty());

        // Add blur
        GaussianBlur blur = new GaussianBlur(10);
        background.setEffect(blur);

        VBox loginContainer = createLoginContainer();
        root.getChildren().addAll(background, loginContainer);

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getStylesheet());
        return scene;
    }

    private VBox createLoginContainer() {
        VBox container = new VBox(25);
        container.setAlignment(Pos.CENTER);
        container.setMaxWidth(450);
        container.setMaxHeight(600);
        container.setPadding(new Insets(50, 40, 50, 40));

        // Glass look
        container.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.15);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.3);" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 20;"
        );

        // Shadow
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(138, 43, 226, 0.4));
        shadow.setRadius(30);
        shadow.setSpread(0.2);
        container.setEffect(shadow);

        // Title
        Label title = new Label("LUXURY RENTALS");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Premium Car Rental Experience");
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8);");

        // Email
        Label emailLabel = new Label("Email");
        emailLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: rgba(255, 255, 255, 0.6);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.4);" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 12;" +
                        "-fx-font-size: 14px;"
        );
        emailField.setPrefHeight(45);

        // Password
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: rgba(255, 255, 255, 0.6);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.4);" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 12;" +
                        "-fx-font-size: 14px;"
        );
        passwordField.setPrefHeight(45);

        TextField visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("Enter your password");
        visiblePasswordField.setStyle(passwordField.getStyle());
        visiblePasswordField.setPrefHeight(45);
        visiblePasswordField.setVisible(false);

        // Sync both fields
        passwordField.textProperty().bindBidirectional(visiblePasswordField.textProperty());

        // Stack them to prevent jump
        StackPane passwordPane = new StackPane(passwordField, visiblePasswordField);

        // Show Password checkbox
        CheckBox showPassword = new CheckBox("Show password");
        showPassword.setStyle("-fx-text-fill: white;");
        showPassword.setOnAction(e -> {
            boolean show = showPassword.isSelected();
            passwordField.setVisible(!show);
            visiblePasswordField.setVisible(show);
        });

        // Login button
        Button loginButton = new Button("LOGIN");
        loginButton.setPrefWidth(370);
        loginButton.setPrefHeight(50);
        loginButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        loginButton.setOnAction(e -> {
            String email = emailField.getText();
            String password = passwordField.isVisible() ? passwordField.getText() : visiblePasswordField.getText();

            if (email.isEmpty() || password.isEmpty()) {
                showAlert("Please fill in all fields");
                return;
            }

            Databse db = new Databse();
            Client loggedClient = null;
            Admin loggedAdmin = null;

            // ✅ Check Clients
            for (Client c : db.fetchClients()) {
                if (c.getEmail().equalsIgnoreCase(email) && c.getPassword().equals(password)) {
                    loggedClient = c;
                    break;
                }
            }

            // ✅ Check Admins
            if (loggedClient == null) { // only check admin if not client
                for (Admin a : db.fetchAdmins()) {
                    if (a.getEmail().equalsIgnoreCase(email) && a.getPassword().equals(password)) {
                        loggedAdmin = a;
                        break;
                    }
                }
            }

            // ✅ Navigate accordingly
            if (loggedClient != null) {
                showAlert("✅ Login successful! Welcome, " + loggedClient.getFname());
                db.updateCarAvailability();
                HomeStage home = new HomeStage(stage, loggedClient);
                stage.setScene(home.getScene());
                stage.setTitle("Car Rental - Home");
                stage.centerOnScreen();

            } else if (loggedAdmin != null) {
                showAlert("✅ Welcome Admin " + loggedAdmin.getFname());
                db.updateCarAvailability();
                AdminAddCar adminPage = new AdminAddCar(stage, loggedAdmin);
                stage.setScene(adminPage.getScene());
                stage.setTitle("Car Rental - Admin Panel");
                stage.centerOnScreen();

            } else {
                showAlert("❌ Invalid email or password!");
            }
        });


        // Forgot password
        Hyperlink forgotPassword = new Hyperlink("Forgot password?");
        forgotPassword.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.9);");
        forgotPassword.setOnAction(e -> {
            String email = emailField.getText().trim();
            if (email.isEmpty()) {
                showAlert("Please enter your email so we can send you a recovery password.");
            } else {
                showAlert("An email has been sent to " + email + " with instructions to reset your password.");
            }
        });

        // Sign up link
        HBox signUpBox = new HBox(5);
        signUpBox.setAlignment(Pos.CENTER);
        Label noAccount = new Label("Don't have an account?");
        noAccount.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8);");
        Hyperlink signUp = new Hyperlink("Sign up");
        signUp.setStyle("-fx-text-fill: #EC4899; -fx-font-weight: bold;");

        signUp.setOnAction(e -> {
            CarRentalSignUp signUpPage = new CarRentalSignUp(stage);
            stage.setScene(signUpPage.getScene());
            stage.setTitle("Car Rental - Sign Up");
            stage.centerOnScreen();
        });


        signUpBox.getChildren().addAll(noAccount, signUp);

        Region spacer = new Region();
        spacer.setPrefHeight(10);

        // Add everything
        container.getChildren().addAll(
                title,
                subtitle,
                spacer,
                emailLabel,
                emailField,
                passwordLabel,
                passwordPane,   // ✅ prevents jump
                showPassword,
                loginButton,
                forgotPassword,
                signUpBox
        );

        return container;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Car Rental System");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getStylesheet() {
        return "data:text/css," +
                ".text-field:focused, .password-field:focused {" +
                "    -fx-border-color: #EC4899;" +
                "    -fx-border-width: 2;" +
                "}" +
                ".check-box .box {" +
                "    -fx-background-color: rgba(255, 255, 255, 0.2);" +
                "    -fx-border-color: rgba(255, 255, 255, 0.4);" +
                "}" +
                ".check-box:selected .mark {" +
                "    -fx-background-color: #EC4899;" +
                "}";
    }
}
