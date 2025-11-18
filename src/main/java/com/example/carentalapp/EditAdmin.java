package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.regex.Pattern;

public class EditAdmin {

    private Stage stage;
    private Databse database;
    private Admin loggedInAdmin;

    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z]+$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?!.*\\s).{6,}$"
    );

    public EditAdmin(Stage stage, Admin admin) {
        this.stage = stage;
        this.database = new Databse();
        this.loggedInAdmin = admin;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        VBox container = createEditContainer();
        scrollPane.setContent(container);
        root.setCenter(scrollPane);

        return new Scene(root, 1400, 900);
    }

    // === SIDEBAR (same as CreateAdmin) ===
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
                "Edit Car",
                "Search Client",
                "Search Car",
                "Edit Admin"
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
            case "Create Admin":
                stage.setScene(new CreateAdmin(stage, loggedInAdmin).getScene());
                break;
            case "Edit Admin":
                stage.setScene(new EditAdmin(stage, loggedInAdmin).getScene());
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
            case "Edit csv":
                stage.setScene(new ManagecsvStage(stage, loggedInAdmin).getScene());
                break;
            case "➕ Add Car":
                stage.setScene(new AdminAddCar(stage, loggedInAdmin).getScene());
                break;
            case "Search Car":
                stage.setScene(new AdminSearchCar(stage,loggedInAdmin).getScene());
                break;
        }
    }

    // === MAIN CONTENT ===
    private VBox createEditContainer() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(50));
        container.setMaxWidth(600);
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
        container.setEffect(shadow);

        Label title = new Label("Edit Admin Information");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: white;");

        Label emailLabel = new Label("Search by Email");
        emailLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        TextField emailField = new TextField();
        emailField.setPromptText("admin@example.com");
        emailField.setStyle(getInputStyle());
        emailField.setPrefHeight(45);

        Button searchBtn = new Button("Search");
        searchBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 10; -fx-cursor: hand;"
        );

        Label message = new Label();
        message.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 13px;");

        // Editable fields (hidden until admin found)
        TextField fnameField = new TextField();
        TextField lnameField = new TextField();
        TextField passwordField = new TextField(); // password visible as text

        fnameField.setStyle(getInputStyle());
        lnameField.setStyle(getInputStyle());
        passwordField.setStyle(getInputStyle());
        fnameField.setPromptText("First name");
        lnameField.setPromptText("Last name");
        passwordField.setPromptText("Password (visible)");

        fnameField.setVisible(false);
        lnameField.setVisible(false);
        passwordField.setVisible(false);

        Button updateBtn = new Button("Update Admin");
        updateBtn.setVisible(false);
        updateBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #7C3AED, #DB2777);" +
                        "-fx-text-fill: white; -fx-font-weight: bold;" +
                        "-fx-background-radius: 10; -fx-cursor: hand;"
        );

        // Search logic (no regex check)
        searchBtn.setOnAction(e -> {
            String email = emailField.getText().trim();

            if (email.isEmpty()) {
                message.setText("❌ Please enter an email to search.");
                return;
            }

            Admin found = database.getAdminByEmail(email);
            if (found == null) {
                message.setText("❌ No admin found with this email.");
                fnameField.setVisible(false);
                lnameField.setVisible(false);
                passwordField.setVisible(false);
                updateBtn.setVisible(false);
            } else {
                message.setText("");
                fnameField.setText(found.getFname());
                lnameField.setText(found.getLname());
                passwordField.setText(found.getPassword());

                fnameField.setVisible(true);
                lnameField.setVisible(true);
                passwordField.setVisible(true);
                updateBtn.setVisible(true);

                updateBtn.setOnAction(ev -> {
                    String newF = fnameField.getText().trim();
                    String newL = lnameField.getText().trim();
                    String newP = passwordField.getText();

                    if (!NAME_PATTERN.matcher(newF).matches()) {
                        message.setText("❌ First name can only contain letters!");
                        return;
                    }

                    if (!NAME_PATTERN.matcher(newL).matches()) {
                        message.setText("❌ Last name can only contain letters!");
                        return;
                    }

                    if (!PASSWORD_PATTERN.matcher(newP).matches()) {
                        message.setText("❌ Password must have 1 uppercase, 1 lowercase, 1 digit, and be at least 6 chars!");
                        return;
                    }

                    found.setFname(newF);
                    found.setLname(newL);
                    found.setPassword(newP);

                    boolean updated = database.updateAdmin(found);
                    if (updated) {
                        message.setTextFill(Color.LIGHTGREEN);
                        message.setText("✅ Admin updated successfully!");
                    } else {
                        message.setTextFill(Color.RED);
                        message.setText("❌ Failed to update admin!");
                    }
                });
            }
        });

        container.getChildren().addAll(
                title,
                emailLabel, emailField, searchBtn,
                fnameField, lnameField, passwordField,
                updateBtn, message
        );

        return container;
    }

    private String getInputStyle() {
        return "-fx-background-color: rgba(255, 255, 255, 0.2);" +
                "-fx-text-fill: white;" +
                "-fx-prompt-text-fill: rgba(255, 255, 255, 0.6);" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: rgba(255, 255, 255, 0.4);" +
                "-fx-border-radius: 10;" +
                "-fx-padding: 12;" +
                "-fx-font-size: 14px;";
    }
}
