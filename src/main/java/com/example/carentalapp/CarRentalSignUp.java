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

import java.util.regex.Pattern;

public class CarRentalSignUp {

    private Stage stage;
    private Databse database;

    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]+$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?!.*\\s).{6,}$"
    );

    public CarRentalSignUp(Stage stage) {
        this.stage = stage;
        this.database = new Databse();
    }

    public Scene getScene() {
        StackPane root = new StackPane();

        // Background
        ImageView background = new ImageView(
                new Image("C:\\Users\\Administrator\\Desktop\\CarRentalPhotos\\WebDevProjectLoad.jpg"));
        background.setPreserveRatio(false);
        background.fitWidthProperty().bind(stage.widthProperty());
        background.fitHeightProperty().bind(stage.heightProperty());
        background.setEffect(new GaussianBlur(10));

        // Scrollable centered container
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox signupContainer = createSignUpContainer();
        scrollPane.setContent(signupContainer);

        // Center the container in the scrollpane
        StackPane scrollContent = new StackPane(signupContainer);
        scrollContent.setAlignment(Pos.CENTER);
        scrollContent.setPadding(new Insets(40));
        scrollPane.setContent(scrollContent);

        root.getChildren().addAll(background, scrollPane);

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getStylesheet());
        return scene;
    }

    private VBox createSignUpContainer() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setMaxWidth(600);
        container.setMinWidth(500);
        container.setPadding(new Insets(50, 40, 50, 40));

        container.setStyle(
                "-fx-background-color: rgba(255, 255, 255, 0.15);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.3);" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 20;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(138, 43, 226, 0.4));
        shadow.setRadius(30);
        shadow.setSpread(0.2);
        container.setEffect(shadow);

        Label title = new Label("Create Account");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Join caRental and drive your dream car");
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8);");

        Region spacer1 = new Region();
        spacer1.setPrefHeight(10);

        // Error message label
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 13px; -fx-font-weight: bold;");
        errorLabel.setWrapText(true);
        errorLabel.setMaxWidth(520);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // First + Last name
        HBox nameBox = new HBox(15);
        nameBox.setAlignment(Pos.CENTER);

        VBox firstNameBox = new VBox(8);
        Label firstNameLabel = new Label("First Name");
        firstNameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First name");
        firstNameField.setStyle(getInputFieldStyle());
        firstNameField.setPrefHeight(45);
        HBox.setHgrow(firstNameBox, Priority.ALWAYS);
        firstNameBox.getChildren().addAll(firstNameLabel, firstNameField);

        VBox lastNameBox = new VBox(8);
        Label lastNameLabel = new Label("Last Name");
        lastNameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last name");
        lastNameField.setStyle(getInputFieldStyle());
        lastNameField.setPrefHeight(45);
        HBox.setHgrow(lastNameBox, Priority.ALWAYS);
        lastNameBox.getChildren().addAll(lastNameLabel, lastNameField);

        nameBox.getChildren().addAll(firstNameBox, lastNameBox);

        // Email
        Label emailLabel = new Label("Email Address");
        emailLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        TextField emailField = new TextField();
        emailField.setPromptText("your.email@example.com");
        emailField.setStyle(getInputFieldStyle());
        emailField.setPrefHeight(45);

        // Password + icon button
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create a strong password");
        passwordField.setStyle(getInputFieldStyle());
        passwordField.setPrefHeight(45);

        TextField showPasswordField = new TextField();
        showPasswordField.setManaged(false);
        showPasswordField.setVisible(false);
        showPasswordField.setStyle(getInputFieldStyle());
        showPasswordField.setPrefHeight(45);

        showPasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        // Eye icon button 👁️
        Button toggleShowPassword = new Button("👁️");
        toggleShowPassword.setPrefSize(45, 45);
        toggleShowPassword.setStyle(
                "-fx-background-color: rgba(255,255,255,0.25);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        toggleShowPassword.setOnAction(e -> {
            boolean showing = showPasswordField.isVisible();
            if (showing) {
                showPasswordField.setManaged(false);
                showPasswordField.setVisible(false);
                passwordField.setManaged(true);
                passwordField.setVisible(true);
                toggleShowPassword.setText("👁️");
            } else {
                showPasswordField.setManaged(true);
                showPasswordField.setVisible(true);
                passwordField.setManaged(false);
                passwordField.setVisible(false);
                toggleShowPassword.setText("👁️‍🗨️");
            }
        });

        HBox passwordBox = new HBox(10, passwordField, showPasswordField, toggleShowPassword);
        passwordBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(passwordField, Priority.ALWAYS);
        HBox.setHgrow(showPasswordField, Priority.ALWAYS);

        // Password requirements hint
        Label passwordHint = new Label("• Min 6 characters • 1 uppercase • 1 lowercase • 1 digit • No spaces");
        passwordHint.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6); -fx-font-size: 11px;");
        passwordHint.setWrapText(true);

        // Confirm Password
        Label confirmPasswordLabel = new Label("Confirm Password");
        confirmPasswordLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Re-enter your password");
        confirmPasswordField.setStyle(getInputFieldStyle());
        confirmPasswordField.setPrefHeight(45);

        // Terms
        CheckBox termsCheckBox = new CheckBox("I agree to the Terms & Conditions and Privacy Policy");
        termsCheckBox.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
        termsCheckBox.setWrapText(true);

        // Sign Up button
        Button signUpButton = new Button("CREATE ACCOUNT");
        signUpButton.setPrefHeight(50);
        signUpButton.setMaxWidth(Double.MAX_VALUE);
        signUpButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        signUpButton.setOnMouseEntered(e ->
                signUpButton.setStyle(
                        "-fx-background-color: linear-gradient(to right, #7C3AED, #DB2777);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 16px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                ));
        signUpButton.setOnMouseExited(e ->
                signUpButton.setStyle(
                        "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 16px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                ));

        // Sign Up button action with validation
        signUpButton.setOnAction(e -> {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            boolean termsAccepted = termsCheckBox.isSelected();

            // Validate inputs
            String errorMessage = validateInputs(firstName, lastName, email, password, confirmPassword, termsAccepted);

            if (errorMessage != null) {
                showError(errorLabel, errorMessage);
                return;
            }

            // ✅ Check that the email doesn't exist in client OR admin tables
            boolean existsInClients = database.emailExistsInTable("client", email);
            boolean existsInAdmins = database.emailExistsInTable("admin", email);

            if (existsInClients || existsInAdmins) {
                showError(errorLabel, "❌ This email is already used in another account!");
                return;
            }

            // Create client object
            Client newClient = new Client();
            newClient.setFname(firstName);
            newClient.setLname(lastName);
            newClient.setEmail(email);
            newClient.setPassword(password);

            // Insert into database
            boolean success = database.insertClient(newClient);

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Account created successfully! You can now sign in.");
                alert.showAndWait();

                CarRentalLogin loginPage = new CarRentalLogin(stage);
                stage.setScene(loginPage.getScene());
            } else {
                showError(errorLabel, "❌ Database error occurred while creating the account.");
            }
        });


        // Sign-in link
        HBox signInBox = new HBox(5);
        signInBox.setAlignment(Pos.CENTER);
        Label haveAccount = new Label("Already have an account?");
        haveAccount.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8);");
        Hyperlink signIn = new Hyperlink("Sign in");
        signIn.setStyle("-fx-text-fill: #EC4899; -fx-font-weight: bold;");
        signIn.setOnAction(e -> {
            CarRentalLogin loginPage = new CarRentalLogin(stage);
            stage.setScene(loginPage.getScene());
        });
        signInBox.getChildren().addAll(haveAccount, signIn);

        container.getChildren().addAll(
                title,
                subtitle,
                spacer1,
                errorLabel,
                nameBox,
                emailLabel,
                emailField,
                passwordLabel,
                passwordBox,
                passwordHint,
                confirmPasswordLabel,
                confirmPasswordField,
                termsCheckBox,
                signUpButton,
                signInBox
        );

        return container;
    }

    private String validateInputs(String firstName, String lastName, String email,
                                  String password, String confirmPassword, boolean termsAccepted) {
        // Check if fields are empty
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()) {
            return "❌ All fields are required!";
        }

        // Validate first name
        if (!NAME_PATTERN.matcher(firstName).matches()) {
            return "❌ First name can only contain letters (no spaces or special characters)!";
        }

        // Validate last name
        if (!NAME_PATTERN.matcher(lastName).matches()) {
            return "❌ Last name can only contain letters (no spaces or special characters)!";
        }

        // Validate email
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return "❌ Please enter a valid email address!";
        }

        // Validate password
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            return "❌ Password must be at least 6 characters with 1 uppercase, 1 lowercase, 1 digit, and no spaces!";
        }

        // Check password match
        if (!password.equals(confirmPassword)) {
            return "❌ Passwords do not match!";
        }

        // Check terms acceptance
        if (!termsAccepted) {
            return "❌ You must agree to the Terms & Conditions!";
        }

        return null; // No errors
    }

    private void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private String getInputFieldStyle() {
        return "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                "-fx-text-fill: white;" +
                "-fx-prompt-text-fill: rgba(255, 255, 255, 0.6);" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: rgba(255, 255, 255, 0.4);" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 12;" +
                "-fx-font-size: 14px;";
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
                "}" +
                ".scroll-pane > .viewport {" +
                "    -fx-background-color: transparent;" +
                "}" +
                ".scroll-pane {" +
                "    -fx-background-color: transparent;" +
                "    -fx-border-color: transparent;" +
                "}";
    }
}