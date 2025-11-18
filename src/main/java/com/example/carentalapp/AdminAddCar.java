package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList;

public class AdminAddCar {

    private Stage stage;
    private Admin loggedInAdmin;
    private BorderPane mainLayout;
    private VBox contentArea;

    public AdminAddCar(Stage stage, Admin admin) {
        this.stage = stage;
        this.loggedInAdmin = admin;
    }

    public Scene getScene() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        // Left Sidebar Menu
        VBox sidebar = createSidebar();
        mainLayout.setLeft(sidebar);

        // Content Area
        contentArea = new VBox(20);
        contentArea.setPadding(new Insets(40));
        contentArea.setAlignment(Pos.TOP_CENTER);
        contentArea.setStyle("-fx-background-color: transparent;");

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainLayout.setCenter(scrollPane);

        // Only Add Car view
        showAddCarView();

        return new Scene(mainLayout, 1400, 900);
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

        // Admin Header
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 20, 0));

        Label adminLabel = new Label("Admin Panel");
        adminLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        adminLabel.setStyle("-fx-text-fill: linear-gradient(to right, #8B5CF6, #EC4899);");

        Label welcomeLabel = new Label("Welcome, " + loggedInAdmin.getFname());
        welcomeLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");

        header.getChildren().addAll(adminLabel, welcomeLabel);

        // Menu Items
        ListView<String> menuList = new ListView<>();
        menuList.getItems().addAll(
                "➕ Add Car",
                "Edit csv",
                "See Messages",
                "Edit Car",
                "Search Client",
                "Search Car",
                "Edit Admin"
        );
        menuList.setPrefHeight(400);
        menuList.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: transparent;" +
                        "-fx-control-inner-background: transparent;"
        );

        menuList.setOnMouseClicked(event -> {
            String selected = menuList.getSelectionModel().getSelectedItem();
            if (selected == null) return;

            switch (selected) {
                case "➕ Add Car":
                    showAddCarView();
                    break;

                case "Edit csv":
                    ManagecsvStage manageCSV = new ManagecsvStage(stage, loggedInAdmin);
                    stage.setScene(manageCSV.getScene());
                    break;

                case "See Messages":
                    MessagesStage m=new MessagesStage(stage,loggedInAdmin);
                    stage.setScene(m.getScene());
                    break;

                case "Edit Car":
                    AdminEditCar editCar = new AdminEditCar(stage,loggedInAdmin);
                    stage.setScene(editCar.getScene());
                    break;

                case "Search Client":
                    AdminSearchClient adminSearchClient=new AdminSearchClient(stage,loggedInAdmin);
                    stage.setScene(adminSearchClient.getScene());
                    break;

                case "Create Admin":
                    CreateAdmin ca=new CreateAdmin(stage,loggedInAdmin);
                    stage.setScene(ca.getScene());
                    break;


                case "Edit Admin":
                    EditAdmin ea=new EditAdmin(stage,loggedInAdmin);
                    stage.setScene(ea.getScene());
                    break;

                case "Search Car":
                    AdminSearchCar as=new AdminSearchCar(stage,loggedInAdmin);
                    stage.setScene(as.getScene());
                    break;
                    // you can add other options later like:
                // case "📋 View All Cars":
                //      new AdminViewCars(stage, loggedInAdmin);
                //      break;
            }
        });


        // Style list cells
        menuList.setCellFactory(lv -> new ListCell<String>() {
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

        // Logout Button
        Button logoutBtn = new Button("🚪 Logout");
        logoutBtn.setPrefWidth(240);
        logoutBtn.setPrefHeight(45);
        logoutBtn.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.2);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #EF4444;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        logoutBtn.setOnAction(e -> {
            CarRentalLogin loginPage = new CarRentalLogin(stage);
            stage.setScene(loginPage.getScene());
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(header, menuList, spacer, logoutBtn);
        return sidebar;
    }

    // === ADD CAR VIEW ===
    private void showAddCarView() {
        contentArea.getChildren().clear();

        Label title = new Label("➕ Add New Car");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        VBox formBox = new VBox(20);
        formBox.setMaxWidth(700);
        formBox.setPadding(new Insets(40));
        formBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 20;"
        );
        formBox.setAlignment(Pos.CENTER_LEFT);

        TextField brandField = createStyledTextField("Brand (e.g., Toyota)");
        TextField modelField = createStyledTextField("Model (e.g., Corolla)");
        TextField priceField = createStyledTextField("Price Per Day ($)");
        TextField plateField = createStyledTextField("Plate Number");
        TextArea descField = createStyledTextArea("Description");

        descField.setPrefHeight(100);

        HBox imageBox = new HBox(10);
        imageBox.setAlignment(Pos.CENTER_LEFT);
        TextField imageField = createStyledTextField("Image Path");
        imageField.setPrefWidth(450);
        Button browseBtn = new Button("Browse");
        browseBtn.setPrefHeight(45);
        browseBtn.setStyle(
                "-fx-background-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;"
        );
        browseBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Car Image");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
            );
            File file = fileChooser.showOpenDialog(stage);
            if (file != null) imageField.setText(file.getAbsolutePath());
        });
        imageBox.getChildren().addAll(imageField, browseBtn);

        Button addBtn = new Button("Add Car");
        addBtn.setPrefHeight(55);
        addBtn.setPrefWidth(650);
        addBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
        );
        addBtn.setOnAction(e -> {
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            String priceStr = priceField.getText().trim();
            String desc = descField.getText().trim();
            String imagePath = imageField.getText().trim();
            String plate = plateField.getText().trim();

            if (brand.isEmpty() || model.isEmpty() || priceStr.isEmpty() ||
                    desc.isEmpty() || imagePath.isEmpty() || plate.isEmpty()) {
                showAlert("Error", "Please fill in all fields", Alert.AlertType.ERROR);
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid price format", Alert.AlertType.ERROR);
                return;
            }

            Databse db = new Databse();

            ArrayList<Car> carArrayList = db.fetchCarsNotOutOfService();
            boolean foundPlate = false;

            for (Car c : carArrayList) {
                if (c.getPlate_number().equalsIgnoreCase(plate)) {
                    foundPlate = true;
                    break;
                }
            }

            if (foundPlate) {
                showAlert("Error", "Plate number already exists.", Alert.AlertType.ERROR);
            } else {
                boolean success = db.insertCar(brand, model, price, imagePath, desc, plate);
                if (success) {
                    showAlert("Success", "Car added successfully!", Alert.AlertType.INFORMATION);
                    brandField.clear();
                    modelField.clear();
                    priceField.clear();
                    descField.clear();
                    imageField.clear();
                    plateField.clear();
                } else {
                    showAlert("Error", "Failed to add car to database.", Alert.AlertType.ERROR);
                }
            }
        });


        formBox.getChildren().addAll(brandField, modelField, priceField, plateField, descField, imageBox, addBtn);
        contentArea.getChildren().addAll(title, formBox);
    }

    // === STYLED FIELDS ===
    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(45);
        field.setStyle(
                "-fx-background-color: rgba(255,255,255,0.1);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: rgba(255,255,255,0.6);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(255,255,255,0.3);" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 12;" +
                        "-fx-font-size: 14px;"
        );
        return field;
    }

    private TextArea createStyledTextArea(String prompt) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.setWrapText(true);
        area.setStyle(
                " -fx-background-color: rgba(255,255,255,0.1);"+
                        "-fx-text-fill: black;"+
                        "  -fx-prompt-text-fill: black;"+
                        " -fx-background-radius: 10;"+
                        "fx-border-color: rgba(255,255,255,0.3);"+
                        "-fx-border-radius: 10;"+
                        "-fx-padding: 12;"+
                        "-fx-font-size: 14px"
        );
        return area;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
