package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

public class ManagecsvStage {

    private static final String CSV_PATH = "C:\\Users\\Administrator\\Desktop\\CarRentalPhotos\\MainPhotos.csv";
    private static final int MAX_URLS = 3;

    private final Stage stage;
    private final Admin loggedInAdmin;

    private BorderPane mainLayout;
    private VBox contentArea;

    private ListView<String> urlListView;
    private TilePane carsGrid;
    private Button addBtn;
    private Button deleteBtn;


    // === New field ===
    private ComboBox<String> plateComboBox;
    private ArrayList<Car> allCars;


    private final Databse db = new Databse();

    public ManagecsvStage(Stage stage, Admin admin) {
        this.stage = stage;
        this.loggedInAdmin = admin;
    }

    public Scene getScene() {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        VBox sidebar = createSidebar();
        mainLayout.setLeft(sidebar);

        contentArea = new VBox(20);
        contentArea.setPadding(new Insets(40));
        contentArea.setAlignment(Pos.TOP_CENTER);
        contentArea.setStyle("-fx-background-color: transparent;");

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainLayout.setCenter(scrollPane);

        showManageImagesView();

        return new Scene(mainLayout, 1400, 900);
    }

    // === SIDEBAR (same look & feel) ===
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

        Label adminLabel = new Label("Admin Panel");
        adminLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        adminLabel.setStyle("-fx-text-fill: linear-gradient(to right, #8B5CF6, #EC4899);");

        Label welcomeLabel = new Label("Welcome, " + loggedInAdmin.getFname());
        welcomeLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");

        header.getChildren().addAll(adminLabel, welcomeLabel);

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
                AdminAddCar a=new AdminAddCar(stage,loggedInAdmin)   ;
                stage.setScene(a.getScene());

                    break;

                case "Edit csv":

                    break;

                case "See Messages":
                    MessagesStage m=new MessagesStage(stage,loggedInAdmin);
                    stage.setScene(m.getScene());
                    break;

                case "Search Car":
                    stage.setScene(new AdminSearchCar(stage,loggedInAdmin).getScene());
                    break;

                case "Edit car":
                    AdminEditCar adminEditCar=new AdminEditCar(stage,loggedInAdmin);
                    stage.setScene(adminEditCar.getScene());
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

    // === MAIN VIEW ===
    private void showManageImagesView() {
        contentArea.getChildren().clear();

        Label title = new Label("🖼 Manage Car Images (CSV-backed)");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        // URL list + controls
        VBox urlBox = new VBox(12);
        urlBox.setMaxWidth(900);
        urlBox.setPadding(new Insets(20));
        urlBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 16;"
        );

        Label urlsLabel = new Label("Current Image URLs (max 3)");
        urlsLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 16px; -fx-font-weight: bold;");

        urlListView = new ListView<>();
        urlListView.setPrefHeight(160);
        urlListView.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-control-inner-background: rgba(15, 23, 42, 0.8);" +
                        "-fx-text-fill: white;"
        );

        // Set cell factory to ensure text is visible
        urlListView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(item);
                    setStyle(
                            "-fx-background-color: rgba(15, 23, 42, 0.6);" +
                                    "-fx-text-fill: #E0E7FF;" +
                                    "-fx-font-size: 13px;" +
                                    "-fx-padding: 8;"
                    );
                }
            }
        });

        HBox controls = new HBox(10);
        controls.setAlignment(Pos.CENTER_LEFT);

        plateComboBox = new ComboBox<>();
        plateComboBox.setPrefWidth(540);
        plateComboBox.setPromptText("Select a car by plate number");
        plateComboBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.1);" +
                        "-fx-text-fill: #E0E7FF;" +
                        "-fx-font-size: 14px;" +
                        "-fx-border-color: rgba(255,255,255,0.3);" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10;"
        );

        // ✅ Load cars from DB but exclude those already in CSV
        allCars = db.fetchCars();
        List<String> urlsInCsv = readCsv();

        for (Car c : allCars) {
            if (!urlsInCsv.contains(c.getImage())) {
                plateComboBox.getItems().add(c.getPlate_number());
            }
        }

        addBtn = new Button("Add URL");
        addBtn.setPrefHeight(45);
        addBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;"
        );
        addBtn.setOnAction(e -> {
            onAddUrl();

            // ✅ Refresh ComboBox after adding
            plateComboBox.getItems().clear();
            List<String> updatedCsv = readCsv();
            for (Car c : allCars) {
                if (!updatedCsv.contains(c.getImage())) {
                    plateComboBox.getItems().add(c.getPlate_number());
                }
            }
        });

        deleteBtn = new Button("Delete Selected");
        deleteBtn.setPrefHeight(45);
        deleteBtn.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.2);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #EF4444;" +
                        "-fx-border-radius: 10;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;"
        );
        deleteBtn.setOnAction(e -> {
            onDeleteSelected();

            // ✅ Refresh ComboBox after deleting
            plateComboBox.getItems().clear();
            List<String> updatedCsv = readCsv();
            for (Car c : allCars) {
                if (!updatedCsv.contains(c.getImage())) {
                    plateComboBox.getItems().add(c.getPlate_number());
                }
            }
        });

        controls.getChildren().addAll(plateComboBox, addBtn, deleteBtn);
        urlBox.getChildren().addAll(urlsLabel, urlListView, controls);

        // Cars grid
        carsGrid = new TilePane();
        carsGrid.setHgap(16);
        carsGrid.setVgap(16);
        carsGrid.setPrefColumns(3);
        carsGrid.setPadding(new Insets(10, 0, 0, 0));
        carsGrid.setStyle("-fx-background-color: transparent;");

        VBox gridWrapper = new VBox(12, new Label("Associated Cars (from DB)"), carsGrid);
        ((Label) gridWrapper.getChildren().get(0)).setStyle(
                "-fx-text-fill: rgba(255,255,255,0.9); -fx-font-size: 16px; -fx-font-weight: bold;"
        );
        gridWrapper.setMaxWidth(1100);

        contentArea.getChildren().addAll(title, urlBox, gridWrapper);

        refreshDataAndUI();
    }




    private void onAddUrl() {
        String selectedPlate = plateComboBox.getValue();
        if (selectedPlate == null || selectedPlate.trim().isEmpty()) {
            showAlert("Error", "Please select a car plate number first.", Alert.AlertType.ERROR);
            return;
        }

        // Find the selected car
        Car selectedCar = allCars.stream()
                .filter(c -> c.getPlate_number().equals(selectedPlate))
                .findFirst()
                .orElse(null);

        if (selectedCar == null) {
            showAlert("Error", "Car not found in database.", Alert.AlertType.ERROR);
            return;
        }

        String path = selectedCar.getImage(); // ✅ use image path from DB

        List<String> urls = readCsv();
        if (urls.size() >= MAX_URLS) {
            showAlert("Limit Reached", "Maximum of " + MAX_URLS + " URLs. Delete one before adding.", Alert.AlertType.WARNING);
            return;
        }

        if (urls.contains(path)) {
            showAlert("Duplicate", "This image path is already in the list.", Alert.AlertType.INFORMATION);
            return;
        }

        urls.add(path);
        writeCsv(urls);
        plateComboBox.setValue(null);
        refreshDataAndUI();
        showAlert("Success", "Image from selected car added.", Alert.AlertType.INFORMATION);

        // Refresh ComboBox after changes
        plateComboBox.getItems().clear();
        for (Car c : allCars) {
            if (!readCsv().contains(c.getImage())) {
                plateComboBox.getItems().add(c.getPlate_number());
            }
        }

    }


    private void onDeleteSelected() {
        String selected = urlListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No Selection", "Please select a URL to delete.", Alert.AlertType.WARNING);
            return;
        }
        List<String> urls = readCsv();
        urls.remove(selected);
        writeCsv(urls);
        refreshDataAndUI();
        showAlert("Removed", "URL deleted.", Alert.AlertType.INFORMATION);

        // Refresh ComboBox after changes
        plateComboBox.getItems().clear();
        for (Car c : allCars) {
            if (!readCsv().contains(c.getImage())) {
                plateComboBox.getItems().add(c.getPlate_number());
            }
        }

    }

    // === Data/UI sync ===
    private void refreshDataAndUI() {
        List<String> urls = readCsv();

        // ListView
        urlListView.getItems().setAll(urls);

        // Enable/disable buttons based on limits
        addBtn.setDisable(urls.size() >= MAX_URLS);
        deleteBtn.setDisable(urls.isEmpty());

        // Grid of cars
        carsGrid.getChildren().clear();
        if (urls.isEmpty()) {
            carsGrid.getChildren().add(emptyCard("No URLs in CSV.\nAdd up to 3 using Browse → Add URL."));
            return;
        }

        for (String url : urls) {
            Car car = db.getCarByImage(url);  // <-- Expected DB method
            if (car != null) {
                carsGrid.getChildren().add(createCarCard(car));
            } else {
                carsGrid.getChildren().add(missingCard(url));
            }
        }
    }

    // === CSV helpers ===
    private List<String> readCsv() {
        File f = new File(CSV_PATH);
        if (!f.exists()) return new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
            return lines.stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .distinct()
                    .limit(MAX_URLS)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            showAlert("Error", "Failed to read CSV: " + e.getMessage(), Alert.AlertType.ERROR);
            return new ArrayList<>();
        }
    }

    private void writeCsv(List<String> urls) {
        try (BufferedWriter bw = Files.newBufferedWriter(new File(CSV_PATH).toPath(), StandardCharsets.UTF_8)) {
            for (String s : urls) {
                bw.write(s);
                bw.newLine();
            }
        } catch (IOException e) {
            showAlert("Error", "Failed to write CSV: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // === UI pieces ===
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

    private VBox createCarCard(Car car) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(14));
        card.setPrefWidth(330);
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: rgba(139,92,246,0.25);" +
                        "-fx-border-radius: 16;"
        );

        ImageView iv = new ImageView();
        iv.setFitWidth(300);
        iv.setFitHeight(180);
        iv.setPreserveRatio(false);
        try {
            iv.setImage(new Image(new File(car.getImage()).toURI().toString(), 300, 180, false, true));
        } catch (Exception ignored) { /* fail silent */ }

        Label name = new Label(car.getBrand() + " " + car.getModel());
        name.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label price = new Label(String.format("Plate_number"+ car.getPlate_number()));
        price.setStyle("-fx-text-fill: rgba(255,255,255,0.85); -fx-font-size: 14px;");

        card.getChildren().addAll(iv, name, price);
        return card;
    }

    private VBox missingCard(String url) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(14));
        card.setPrefWidth(330);
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: rgba(239,68,68,0.35);" +
                        "-fx-border-radius: 16;"
        );

        Label title = new Label("No Car Found");
        title.setStyle("-fx-text-fill: #F87171; -fx-font-size: 16px; -fx-font-weight: bold;");
        Label msg = new Label("URL not found in DB:\n" + url);
        msg.setStyle("-fx-text-fill: rgba(255,255,255,0.85); -fx-font-size: 13px;");
        msg.setWrapText(true);
        card.getChildren().addAll(title, msg);
        return card;
    }

    private VBox emptyCard(String message) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(24));
        card.setPrefWidth(330);
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: rgba(139,92,246,0.25);" +
                        "-fx-border-radius: 16;"
        );
        Label msg = new Label(message);
        msg.setStyle("-fx-text-fill: rgba(255,255,255,0.85); -fx-font-size: 14px;");
        msg.setWrapText(true);
        card.getChildren().add(msg);
        return card;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
