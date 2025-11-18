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
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class AdminSearchCar {

    private Stage stage;
    private Admin loggedInAdmin;
    private BorderPane mainLayout;
    private VBox contentArea;
    private ArrayList<Car> allCars; // Store all cars for filtering

    // Filter fields
    private TextField brandFilter;
    private TextField modelFilter;
    private TextField plateFilter;
    private ComboBox<String> availabilityFilter;

    public AdminSearchCar(Stage stage, Admin admin) {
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

        // Show all cars view
        showAllCarsView();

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
                    AdminAddCar addCar = new AdminAddCar(stage, loggedInAdmin);
                    stage.setScene(addCar.getScene());
                    break;

                case "Edit csv":
                    ManagecsvStage manageCSV = new ManagecsvStage(stage, loggedInAdmin);
                    stage.setScene(manageCSV.getScene());
                    break;

                case "See Messages":
                    MessagesStage m = new MessagesStage(stage, loggedInAdmin);
                    stage.setScene(m.getScene());
                    break;

                case "Edit Car":
                    AdminEditCar editCar = new AdminEditCar(stage, loggedInAdmin);
                    stage.setScene(editCar.getScene());
                    break;

                case "Search Client":
                    AdminSearchClient searchClient = new AdminSearchClient(stage, loggedInAdmin);
                    stage.setScene(searchClient.getScene());
                    break;

                case "Search Car":
                    showAllCarsView();
                    break;

                case "Edit Admin":
                    EditAdmin ea = new EditAdmin(stage, loggedInAdmin);
                    stage.setScene(ea.getScene());
                    break;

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

    // === CREATE FILTER PANEL ===
    private VBox createFilterPanel() {
        VBox filterBox = new VBox(15);
        filterBox.setPadding(new Insets(25));
        filterBox.setMaxWidth(900);
        filterBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 15;"
        );

        Label filterTitle = new Label("🔎 Filter Cars");
        filterTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        filterTitle.setStyle("-fx-text-fill: white;");

        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(20);
        filterGrid.setVgap(15);
        filterGrid.setMaxWidth(850);

        // Brand Filter
        Label brandLabel = new Label("🚗 Brand:");
        brandLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        brandFilter = new TextField();
        brandFilter.setPromptText("Search by brand...");
        brandFilter.setPrefWidth(200);
        styleTextField(brandFilter);
        brandFilter.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // Model Filter
        Label modelLabel = new Label("🏎️ Model:");
        modelLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        modelFilter = new TextField();
        modelFilter.setPromptText("Search by model...");
        modelFilter.setPrefWidth(200);
        styleTextField(modelFilter);
        modelFilter.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // Plate Filter
        Label plateLabel = new Label("🔢 Plate Number:");
        plateLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        plateFilter = new TextField();
        plateFilter.setPromptText("Search by plate...");
        plateFilter.setPrefWidth(200);
        styleTextField(plateFilter);
        plateFilter.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // Availability Filter
        Label availLabel = new Label("✅ Availability:");
        availLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        availabilityFilter = new ComboBox<>();
        availabilityFilter.getItems().addAll("All", "Available", "Rented", "Out of Service");
        availabilityFilter.setValue("All");
        availabilityFilter.setPrefWidth(200);
        styleComboBox(availabilityFilter);
        availabilityFilter.setOnAction(e -> applyFilters());

        // Add to grid
        filterGrid.add(brandLabel, 0, 0);
        filterGrid.add(brandFilter, 0, 1);
        filterGrid.add(modelLabel, 1, 0);
        filterGrid.add(modelFilter, 1, 1);
        filterGrid.add(plateLabel, 2, 0);
        filterGrid.add(plateFilter, 2, 1);
        filterGrid.add(availLabel, 3, 0);
        filterGrid.add(availabilityFilter, 3, 1);

        // Clear button
        Button clearBtn = new Button("🔄 Clear Filters");
        clearBtn.setPrefHeight(40);
        clearBtn.setStyle(
                "-fx-background-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        clearBtn.setOnAction(e -> {
            brandFilter.clear();
            modelFilter.clear();
            plateFilter.clear();
            availabilityFilter.setValue("All");
            applyFilters();
        });

        HBox buttonBox = new HBox(clearBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        filterBox.getChildren().addAll(filterTitle, filterGrid, buttonBox);
        return filterBox;
    }

    // === STYLE TEXT FIELD ===
    private void styleTextField(TextField textField) {
        textField.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.6);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: rgba(255, 255, 255, 0.4);" +
                        "-fx-font-size: 14px;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 8;"
        );
    }

    // === STYLE COMBOBOX ===
    private void styleComboBox(ComboBox<String> comboBox) {
        comboBox.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.6);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 8;"
        );
    }

    // === APPLY FILTERS ===
    private void applyFilters() {
        String brandText = brandFilter.getText().toLowerCase().trim();
        String modelText = modelFilter.getText().toLowerCase().trim();
        String plateText = plateFilter.getText().toLowerCase().trim();
        String availStatus = availabilityFilter.getValue();

        ArrayList<Car> filteredCars = allCars.stream()
                .filter(car -> {
                    boolean matchesBrand = brandText.isEmpty() ||
                            car.getBrand().toLowerCase().contains(brandText);
                    boolean matchesModel = modelText.isEmpty() ||
                            car.getModel().toLowerCase().contains(modelText);
                    boolean matchesPlate = plateText.isEmpty() ||
                            car.getPlate_number().toLowerCase().contains(plateText);

                    boolean matchesAvail = true;
                    if (!availStatus.equals("All")) {
                        if (availStatus.equals("Available")) {
                            matchesAvail = car.isAvailable() &&
                                    (car.getOutOfService() == null || !car.getOutOfService().equalsIgnoreCase("yes"));
                        } else if (availStatus.equals("Rented")) {
                            matchesAvail = !car.isAvailable();
                        } else if (availStatus.equals("Out of Service")) {
                            matchesAvail = car.getOutOfService() != null &&
                                    car.getOutOfService().equalsIgnoreCase("yes");
                        }
                    }

                    return matchesBrand && matchesModel && matchesPlate && matchesAvail;
                })
                .collect(Collectors.toCollection(ArrayList::new));

        updateCarsDisplay(filteredCars);
    }

    // === ALL CARS VIEW ===
    private void showAllCarsView() {
        contentArea.getChildren().clear();

        Label title = new Label("🚗 All Cars");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        // Fetch all cars from database
        Databse db = new Databse();
        allCars = db.fetchCarsNotOutOfService();

        // Create filter panel
        VBox filterPanel = createFilterPanel();

        // Create cars container
        VBox carsContainer = new VBox(15);
        carsContainer.setMaxWidth(900);
        carsContainer.setAlignment(Pos.TOP_CENTER);
        carsContainer.setId("carsContainer"); // For easy reference

        if (allCars.isEmpty()) {
            Label noCars = new Label("No cars found in the database.");
            noCars.setStyle("-fx-text-fill: rgba(255,255,255,0.6); -fx-font-size: 16px;");
            carsContainer.getChildren().add(noCars);
        } else {
            for (Car car : allCars) {
                VBox carCard = createCarCard(car);
                carsContainer.getChildren().add(carCard);
            }
        }

        contentArea.getChildren().addAll(title, filterPanel, carsContainer);
    }

    // === UPDATE CARS DISPLAY ===
    private void updateCarsDisplay(ArrayList<Car> cars) {
        // Find the cars container
        VBox carsContainer = null;
        for (var node : contentArea.getChildren()) {
            if (node.getId() != null && node.getId().equals("carsContainer")) {
                carsContainer = (VBox) node;
                break;
            }
        }

        if (carsContainer == null) return;

        carsContainer.getChildren().clear();

        if (cars.isEmpty()) {
            Label noCars = new Label("No cars match your filter criteria.");
            noCars.setStyle("-fx-text-fill: rgba(255,255,255,0.6); -fx-font-size: 16px;");
            carsContainer.getChildren().add(noCars);
        } else {
            for (Car car : cars) {
                VBox carCard = createCarCard(car);
                carsContainer.getChildren().add(carCard);
            }
        }
    }

    // === CAR CARD ===
    private VBox createCarCard(Car car) {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25));
        card.setMaxWidth(850);
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 15;" +
                        "-fx-cursor: hand;"
        );

        // === CAR IMAGE ===
        ImageView carImage = new ImageView();
        try {
            if (car.getImage() != null && !car.getImage().isEmpty()) {
                carImage.setImage(new Image("file:" + car.getImage()));
            } else {
                carImage.setImage(new Image("file:default_car.png")); // fallback image
            }
        } catch (Exception e) {
            carImage.setImage(new Image("file:default_car.png"));
        }

        carImage.setFitWidth(300);
        carImage.setFitHeight(200);
        carImage.setPreserveRatio(true);
        carImage.setSmooth(true);
        carImage.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 10, 0, 0, 4);");


        // Car Info Grid
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(40);
        infoGrid.setVgap(12);

        Label idLabel = new Label("🆔 Car ID:");
        idLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label idValue = new Label(String.valueOf(car.getId()));
        idValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label brandLabel = new Label("🚗 Brand:");
        brandLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label brandValue = new Label(car.getBrand());
        brandValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label modelLabel = new Label("🏎️ Model:");
        modelLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label modelValue = new Label(car.getModel());
        modelValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label plateLabel = new Label("🔢 Plate:");
        plateLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label plateValue = new Label(car.getPlate_number());
        plateValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label priceLabel = new Label("💵 Price/Day:");
        priceLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label priceValue = new Label("$" + String.format("%.2f", car.getPricePerDay()));
        priceValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label statusLabel = new Label("📊 Status:");
        statusLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");

        Label outOfServiceLabel = new Label("⚙️ Out of Service:");
        outOfServiceLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");

        String outStatus;
        String outColor;

        if (car.getOutOfService() != null &&
                (car.getOutOfService().equalsIgnoreCase("yes")
                        || car.getOutOfService().equalsIgnoreCase("true")
                        || car.getOutOfService().equals("1"))) {

            outStatus = "🚫 Yes";
            outColor = "#F59E0B"; // amber
        } else {
            outStatus = "✅ No";
            outColor = "#10B981"; // green
        }

        Label outOfServiceValue = new Label(outStatus);
        outOfServiceValue.setStyle(
                "-fx-background-color: " + outColor + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 5 12;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 12px;"
        );

        String status;
        String statusColor;

        if (car.isAvailable()) {
            status = "✅ Available";
            statusColor = "#10B981";
        } else {
            status = "🔴 Rented";
            statusColor = "#EF4444";
        }

        Label statusValue = new Label(status);
        statusValue.setStyle(
                "-fx-background-color: " + statusColor + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 5 12;" +
                        "-fx-background-radius: 15;" +
                        "-fx-font-size: 12px;"
        );


        infoGrid.add(idLabel, 0, 0);
        infoGrid.add(idValue, 1, 0);
        infoGrid.add(brandLabel, 2, 0);
        infoGrid.add(brandValue, 3, 0);
        infoGrid.add(modelLabel, 0, 1);
        infoGrid.add(modelValue, 1, 1);
        infoGrid.add(plateLabel, 2, 1);
        infoGrid.add(plateValue, 3, 1);
        infoGrid.add(priceLabel, 0, 2);
        infoGrid.add(priceValue, 1, 2);
        infoGrid.add(statusLabel, 2, 2);
        infoGrid.add(statusValue, 3, 2);
        infoGrid.add(outOfServiceLabel, 0, 3);
        infoGrid.add(outOfServiceValue, 1, 3);


        Button viewRentalsBtn = new Button("View Rental History");
        viewRentalsBtn.setPrefHeight(40);
        viewRentalsBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        viewRentalsBtn.setOnAction(e -> showCarRentals(car));

        card.getChildren().addAll(carImage, infoGrid, viewRentalsBtn);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.8);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.6);" +
                        "-fx-border-radius: 15;" +
                        "-fx-cursor: hand;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 15;" +
                        "-fx-cursor: hand;"
        ));

        return card;
    }

    // === CAR RENTALS VIEW ===
    private void showCarRentals(Car car) {
        contentArea.getChildren().clear();

        // Back button
        Button backBtn = new Button("← Back to All Cars");
        backBtn.setStyle(
                "-fx-background-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> showAllCarsView());

        Label title = new Label("📊 Rental History - " + car.getBrand() + " " + car.getModel());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: white;");

        Label carDetails = new Label("ID: " + car.getId() + " | Plate: " + car.getPlate_number() +
                " | Price: $" + String.format("%.2f", car.getPricePerDay()) + "/day");
        carDetails.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 16px;");

        // Fetch rentals from database for this specific car
        Databse db = new Databse();
        ArrayList<RentalWithClient> rentals = db.fetchCarRentalsWithClients(car.getId());

        VBox rentalsContainer = new VBox(15);
        rentalsContainer.setMaxWidth(1000);
        rentalsContainer.setAlignment(Pos.TOP_CENTER);

        if (rentals.isEmpty()) {
            Label noRentals = new Label("No rental history found for this car.");
            noRentals.setStyle("-fx-text-fill: rgba(255,255,255,0.6); -fx-font-size: 16px;");
            rentalsContainer.getChildren().add(noRentals);
        } else {
            for (RentalWithClient rental : rentals) {
                VBox rentalCard = createRentalWithClientCard(rental);
                rentalsContainer.getChildren().add(rentalCard);
            }
        }

        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.getChildren().addAll(backBtn, title, carDetails);

        contentArea.getChildren().addAll(headerBox, rentalsContainer);
    }

    // === RENTAL WITH CLIENT CARD ===
    private VBox createRentalWithClientCard(RentalWithClient rental) {
        VBox card = new VBox(20);
        card.setPadding(new Insets(25));
        card.setMaxWidth(950);
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 15;"
        );

        // Client Info
        HBox clientInfoBox = new HBox(20);
        clientInfoBox.setAlignment(Pos.CENTER_LEFT);

        Label clientIcon = new Label("👤");
        clientIcon.setStyle("-fx-font-size: 40px;");

        VBox clientDetails = new VBox(8);
        Label clientName = new Label(rental.getClientFname() + " " + rental.getClientLname());
        clientName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        clientName.setStyle("-fx-text-fill: white;");

        Label clientEmail = new Label("📧 " + rental.getClientEmail());
        clientEmail.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 14px;");

        clientDetails.getChildren().addAll(clientName, clientEmail);
        clientInfoBox.getChildren().addAll(clientIcon, clientDetails);

        // Rental Details Grid
        GridPane detailsGrid = new GridPane();
        detailsGrid.setHgap(50);
        detailsGrid.setVgap(15);

        Label startLabel = new Label("📅 Start Date:");
        startLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label startValue = new Label(rental.getStartDate().toString());
        startValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label endLabel = new Label("📅 End Date:");
        endLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label endValue = new Label(rental.getEndDate().toString());
        endValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label priceLabel = new Label("💵 Price/Day:");
        priceLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label priceValue = new Label("$" + String.format("%.2f", rental.getPricePerDay()));
        priceValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label totalLabel = new Label("💰 Total Amount:");
        totalLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label totalValue = new Label("$" + String.format("%.2f", rental.getTotalAmount()));
        totalValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        // Calculate duration
        long days = java.time.temporal.ChronoUnit.DAYS.between(rental.getStartDate(), rental.getEndDate()) + 1;
        Label durationLabel = new Label("⏱️ Duration:");
        durationLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label durationValue = new Label(days + " day(s)");
        durationValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        detailsGrid.add(startLabel, 0, 0);
        detailsGrid.add(startValue, 1, 0);
        detailsGrid.add(endLabel, 2, 0);
        detailsGrid.add(endValue, 3, 0);
        detailsGrid.add(priceLabel, 0, 1);
        detailsGrid.add(priceValue, 1, 1);
        detailsGrid.add(durationLabel, 2, 1);
        detailsGrid.add(durationValue, 3, 1);
        detailsGrid.add(totalLabel, 0, 2);
        detailsGrid.add(totalValue, 1, 2);

        // Status badge
        LocalDate today = LocalDate.now();
        String status;
        String statusColor;

        if (today.isBefore(rental.getStartDate())) {
            status = "🔵 Upcoming";
            statusColor = "#3B82F6";
        } else if (today.isAfter(rental.getEndDate())) {
            status = "✅ Completed";
            statusColor = "#10B981";
        } else {
            status = "🔴 Active";
            statusColor = "#EF4444";
        }

        Label statusLabel = new Label(status);
        statusLabel.setStyle(
                "-fx-background-color: " + statusColor + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 15;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-size: 12px;"
        );

        HBox statusBox = new HBox(statusLabel);
        statusBox.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(clientInfoBox, detailsGrid, statusBox);
        return card;
    }

    // === INNER CLASS: RENTAL WITH CLIENT INFO ===
    static class RentalWithClient {
        private LocalDate startDate;
        private LocalDate endDate;
        private double totalAmount;
        private double pricePerDay;
        private String clientEmail;
        private String clientFname;
        private String clientLname;

        public RentalWithClient(LocalDate startDate, LocalDate endDate, double totalAmount,
                                double pricePerDay, String clientEmail, String clientFname, String clientLname) {
            this.startDate = startDate;
            this.endDate = endDate;
            this.totalAmount = totalAmount;
            this.pricePerDay = pricePerDay;
            this.clientEmail = clientEmail;
            this.clientFname = clientFname;
            this.clientLname = clientLname;
        }

        public LocalDate getStartDate() { return startDate; }
        public LocalDate getEndDate() { return endDate; }
        public double getTotalAmount() { return totalAmount; }
        public double getPricePerDay() { return pricePerDay; }
        public String getClientEmail() { return clientEmail; }
        public String getClientFname() { return clientFname; }
        public String getClientLname() { return clientLname; }
    }
}