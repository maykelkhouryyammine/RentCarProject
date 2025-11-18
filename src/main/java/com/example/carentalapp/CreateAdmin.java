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

public class CreateAdmin {

    private Stage stage;
    private Databse database;
    private Admin loggedInAdmin;


    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]+$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?!.*\\s).{6,}$"
    );

    public CreateAdmin(Stage stage,Admin admin) {
        this.stage = stage;
        this.database = new Databse();
        this.loggedInAdmin=admin;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        // Sidebar on the left
        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        // Scrollable centered container in the center
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox signupContainer = createSignUpContainer();
        StackPane scrollContent = new StackPane(signupContainer);
        scrollContent.setAlignment(Pos.CENTER);
        scrollContent.setPadding(new Insets(40));
        scrollPane.setContent(scrollContent);

        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1400, 900);
        scene.getStylesheets().add(getStylesheet());
        return scene;
    }

    // === SIDEBAR ===
    private VBox createSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(30, 20, 30, 20));
        sidebar.setPrefWidth(280);
        sidebar.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.95);" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-width: 0 1 0 0;"
        );

        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 20, 0));

        Label title = new Label("Admin Panel");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #8B5CF6;");

        Label welcome = new Label("Welcome, " + loggedInAdmin.getFname());
        welcome.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");

        header.getChildren().addAll(title, welcome);

        ListView<String> menu = new ListView<>();
        menu.getItems().addAll(
                "➕ Add Car",
                "Edit csv",
                "See Messages",
                "Edit car",
                "Search Client",
                "Create Admin",
                "Edit admin"
        );
        menu.setPrefHeight(400);
        menu.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");

        menu.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item);
                    setStyle(
                            "-fx-background-color: rgba(139, 92, 246, 0.1);" +
                                    "-fx-text-fill: white;" +
                                    "-fx-font-size: 14px;" +
                                    "-fx-padding: 15;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-cursor: hand;"
                    );
                    setOnMouseEntered(e -> setStyle(
                            "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                                    "-fx-text-fill: white;" +
                                    "-fx-font-size: 14px;" +
                                    "-fx-padding: 15;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-cursor: hand;"
                    ));
                    setOnMouseExited(e -> setStyle(
                            "-fx-background-color: rgba(139, 92, 246, 0.1);" +
                                    "-fx-text-fill: white;" +
                                    "-fx-font-size: 14px;" +
                                    "-fx-padding: 15;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-cursor: hand;"
                    ));
                }
            }
        });

        menu.setOnMouseClicked(e -> handleMenuClick(menu.getSelectionModel().getSelectedItem()));

        Button logout = new Button("🚪 Logout");
        logout.setPrefWidth(240);
        logout.setPrefHeight(45);
        logout.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.2);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #EF4444;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        logout.setOnAction(e -> stage.setScene(new CarRentalLogin(stage).getScene()));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(header, menu, spacer, logout);
        return sidebar;
    }

    private void handleMenuClick(String item) {
        if (item == null) return;

        switch (item) {
            case "➕ Add Car":
                stage.setScene(new AdminAddCar(stage, loggedInAdmin).getScene());
                break;
            case "Edit csv":
                stage.setScene(new ManagecsvStage(stage, loggedInAdmin).getScene());
                break;
            case "See Messages":
                stage.setScene(new MessagesStage(stage, loggedInAdmin).getScene());
                break;
            case "Edit car":
                stage.setScene(new AdminEditCar(stage, loggedInAdmin).getScene());
                break;
            case "Search Client":
                stage.setScene(new AdminSearchClient(stage, loggedInAdmin).getScene());
                break;
            case "Create Admin":
                stage.setScene(new CreateAdmin(stage, loggedInAdmin).getScene());
                break;

            case "Edit Admin":
                stage.setScene(new EditAdmin(stage,loggedInAdmin).getScene());
                break;
        }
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

        Label title = new Label("Add a new Admin");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");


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
            Admin newAdmin = new Admin();
            newAdmin.setFname(firstName);
            newAdmin.setLname(lastName);
            newAdmin.setEmail(email);
            newAdmin.setPassword(password);

            // Insert into database
            boolean success = database.insertAdmin(newAdmin,loggedInAdmin);

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Admin created successfully.");
                alert.showAndWait();


            } else {
                showError(errorLabel, "❌ Database error occurred while creating the account.");
            }
        });




        container.getChildren().addAll(
                title,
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
                signUpButton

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