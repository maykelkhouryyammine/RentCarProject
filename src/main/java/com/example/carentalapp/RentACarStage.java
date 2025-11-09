package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.stream.Collectors;

public class RentACarStage {

    private Stage stage;
    private Client loggedInClient;
    private Databse db;
    private FlowPane carsContainer;
    private ArrayList<Car> allCars;

    // Filter controls
    private TextField searchField;
    private ComboBox<String> brandFilter;
    private ComboBox<String> availabilityFilter;
    private Slider minPriceSlider;
    private Slider maxPriceSlider;
    private Label minPriceLabel;
    private Label maxPriceLabel;

    public RentACarStage(Stage stage, Client client) {
        this.stage = stage;
        this.loggedInClient = client;
        this.db = new Databse();
        this.allCars = db.fetchCars();
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        // Navbar
        HBox navbar = createNavbar();
        root.setTop(navbar);

        // Main Content with ScrollPane
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox mainContent = new VBox(30);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(40, 60, 40, 60));
        mainContent.setStyle("-fx-background-color: transparent;");

        // Page Header
        VBox header = createPageHeader();

        // Filter Section
        VBox filterSection = createFilterSection();

        // Cars Grid Container
        carsContainer = new FlowPane();
        carsContainer.setHgap(30);
        carsContainer.setVgap(30);
        carsContainer.setAlignment(Pos.CENTER);
        carsContainer.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.85));

        // Load all cars initially
        displayCars(allCars);

        mainContent.getChildren().addAll(header, filterSection, carsContainer);
        scrollPane.setContent(mainContent);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1400, 900);
        return scene;
    }

    // Create Page Header
    private VBox createPageHeader() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 0, 20, 0));

        Label title = new Label("Rent Your Perfect Car");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 42));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Browse our complete fleet and find the car that suits your needs");
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        subtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7);");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    // Create Filter Section
    private VBox createFilterSection() {
        VBox filterBox = new VBox(20);
        filterBox.setAlignment(Pos.CENTER);
        filterBox.setPadding(new Insets(25));
        filterBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;"
        );
        filterBox.setMaxWidth(1200);

        Label filterTitle = new Label("🔍 Filter Options");
        filterTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        filterTitle.setStyle("-fx-text-fill: white;");

        // Row 1: Search and Brand
        HBox row1 = new HBox(20);
        row1.setAlignment(Pos.CENTER);

        // Search Field
        VBox searchBox = new VBox(8);
        Label searchLabel = new Label("Search (Brand/Model)");
        searchLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 13px;");
        searchField = new TextField();
        searchField.setPromptText("e.g., BMW, Tesla...");
        searchField.setPrefWidth(250);
        searchField.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: rgba(255, 255, 255, 0.5);" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10;"
        );
        searchField.textProperty().addListener((obs, old, newVal) -> applyFilters());
        searchBox.getChildren().addAll(searchLabel, searchField);

        // Brand Filter
        VBox brandBox = new VBox(8);
        Label brandLabel = new Label("Brand");
        brandLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 13px;");
        brandFilter = new ComboBox<>();
        brandFilter.getItems().add("All Brands");
        brandFilter.getItems().addAll(allCars.stream()
                .map(Car::getBrand)
                .distinct()
                .sorted()
                .collect(Collectors.toList()));
        brandFilter.setValue("All Brands");
        brandFilter.setPrefWidth(200);
        brandFilter.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;"
        );
        brandFilter.setOnAction(e -> applyFilters());
        brandBox.getChildren().addAll(brandLabel, brandFilter);

        // Availability Filter
        VBox availBox = new VBox(8);
        Label availLabel = new Label("Availability");
        availLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 13px;");
        availabilityFilter = new ComboBox<>();
        availabilityFilter.getItems().addAll("All Cars", "Available Only", "Rented Only");
        availabilityFilter.setValue("All Cars");
        availabilityFilter.setPrefWidth(180);
        availabilityFilter.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.8);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 8;"
        );
        availabilityFilter.setOnAction(e -> applyFilters());
        availBox.getChildren().addAll(availLabel, availabilityFilter);

        row1.getChildren().addAll(searchBox, brandBox, availBox);

        // Row 2: Price Range Sliders
        HBox row2 = new HBox(40);
        row2.setAlignment(Pos.CENTER);

        // Min Price Slider
        VBox minPriceBox = new VBox(8);
        minPriceLabel = new Label("Min Price: $0");
        minPriceLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 13px; -fx-font-weight: bold;");
        minPriceSlider = new Slider(0, 500, 0);
        minPriceSlider.setShowTickLabels(true);
        minPriceSlider.setShowTickMarks(true);
        minPriceSlider.setMajorTickUnit(100);
        minPriceSlider.setMinorTickCount(5);
        minPriceSlider.setPrefWidth(300);
        minPriceSlider.setStyle("-fx-control-inner-background: rgba(139, 92, 246, 0.3);");
        minPriceSlider.valueProperty().addListener((obs, old, newVal) -> {
            minPriceLabel.setText("Min Price: $" + String.format("%.0f", newVal.doubleValue()));
            applyFilters();
        });
        minPriceBox.getChildren().addAll(minPriceLabel, minPriceSlider);

        // Max Price Slider
        VBox maxPriceBox = new VBox(8);
        maxPriceLabel = new Label("Max Price: $500");
        maxPriceLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 13px; -fx-font-weight: bold;");
        maxPriceSlider = new Slider(0, 500, 500);
        maxPriceSlider.setShowTickLabels(true);
        maxPriceSlider.setShowTickMarks(true);
        maxPriceSlider.setMajorTickUnit(100);
        maxPriceSlider.setMinorTickCount(5);
        maxPriceSlider.setPrefWidth(300);
        maxPriceSlider.setStyle("-fx-control-inner-background: rgba(236, 72, 153, 0.3);");
        maxPriceSlider.valueProperty().addListener((obs, old, newVal) -> {
            maxPriceLabel.setText("Max Price: $" + String.format("%.0f", newVal.doubleValue()));
            applyFilters();
        });
        maxPriceBox.getChildren().addAll(maxPriceLabel, maxPriceSlider);

        row2.getChildren().addAll(minPriceBox, maxPriceBox);

        // Reset Button
        Button resetBtn = new Button("Reset Filters");
        resetBtn.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.2);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 25 10 25;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: #EF4444;" +
                        "-fx-border-radius: 8;"
        );
        resetBtn.setOnAction(e -> resetFilters());

        filterBox.getChildren().addAll(filterTitle, row1, row2, resetBtn);
        return filterBox;
    }

    // Apply Filters
    private void applyFilters() {
        String searchText = searchField.getText().toLowerCase().trim();
        String selectedBrand = brandFilter.getValue();
        String availabilityStatus = availabilityFilter.getValue();
        double minPrice = minPriceSlider.getValue();
        double maxPrice = maxPriceSlider.getValue();

        ArrayList<Car> filteredCars = new ArrayList<>();

        for (Car car : allCars) {
            // Search filter (brand or model)
            boolean matchesSearch = searchText.isEmpty() ||
                    car.getBrand().toLowerCase().contains(searchText) ||
                    car.getModel().toLowerCase().contains(searchText);

            // Brand filter
            boolean matchesBrand = selectedBrand.equals("All Brands") ||
                    car.getBrand().equals(selectedBrand);

            // Availability filter
            boolean matchesAvailability = true;
            if (availabilityStatus.equals("Available Only")) {
                matchesAvailability = car.isAvailable();
            } else if (availabilityStatus.equals("Rented Only")) {
                matchesAvailability = !car.isAvailable();
            }

            // Price filter
            boolean matchesPrice = car.getPricePerDay() >= minPrice &&
                    car.getPricePerDay() <= maxPrice;

            // Add car if all filters match
            if (matchesSearch && matchesBrand && matchesAvailability && matchesPrice) {
                filteredCars.add(car);
            }
        }

        displayCars(filteredCars);
    }

    // Reset All Filters
    private void resetFilters() {
        searchField.clear();
        brandFilter.setValue("All Brands");
        availabilityFilter.setValue("All Cars");
        minPriceSlider.setValue(0);
        maxPriceSlider.setValue(500);
        displayCars(allCars);
    }

    // Display Cars
    private void displayCars(ArrayList<Car> cars) {
        carsContainer.getChildren().clear();

        if (cars.isEmpty()) {
            Label noResults = new Label("No cars found matching your filters");
            noResults.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            noResults.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6);");
            carsContainer.getChildren().add(noResults);
        } else {
            for (Car car : cars) {
                carsContainer.getChildren().add(createCarCard(car));
            }
        }
    }

    // Create Car Card
    private VBox createCarCard(Car car) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.maxWidthProperty().bind(stage.widthProperty().multiply(0.22));
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 15;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(139, 92, 246, 0.3));
        shadow.setRadius(20);
        card.setEffect(shadow);

        // Car Image
        ImageView carImage = new ImageView();
        try {
            Image image = new Image(car.getImage(), 350, 200, false, true);
            carImage.setImage(image);
            carImage.setFitWidth(350);
            carImage.setFitHeight(200);
            carImage.setPreserveRatio(false);
            carImage.setSmooth(true);
            carImage.setCache(true);
            carImage.setStyle("-fx-background-radius: 12; -fx-border-radius: 12;");
            card.getChildren().add(carImage);
        } catch (Exception e) {
            Label fallback = new Label("🚗");
            fallback.setFont(Font.font(80));
            card.getChildren().add(fallback);
        }

        // Car Name
        Label carName = new Label(car.getBrand() + " " + car.getModel());
        carName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        carName.setStyle("-fx-text-fill: white;");

        // Car ID
        Label carId = new Label("ID: " + car.getId());
        carId.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        carId.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.5);");

        // Price
        HBox priceBox = new HBox(8);
        priceBox.setAlignment(Pos.CENTER);
        Label price = new Label("$" + String.format("%.0f", car.getPricePerDay()));
        price.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        price.setStyle("-fx-text-fill: #EC4899;");
        Label perDay = new Label("/ day");
        perDay.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        perDay.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6);");
        priceBox.getChildren().addAll(price, perDay);

        // Availability
        // ✅ Determine real-time availability
        boolean rentedNow = db.isCarRentedNow(car.getId());

        Label availability = new Label();
        availability.setPadding(new Insets(8, 15, 8, 15));
        availability.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        if (rentedNow) {
            availability.setText("✗ Rented");
            availability.setStyle("-fx-background-color: rgba(239,68,68,0.2); -fx-text-fill:#EF4444; -fx-background-radius: 6;");
        } else if (!car.isAvailable()) {
            availability.setText("📅 Booked for Later");
            availability.setStyle("-fx-background-color: rgba(234,179,8,0.2); -fx-text-fill:#EAB308; -fx-background-radius: 6;");
        } else {
            availability.setText("✓ Available");
            availability.setStyle("-fx-background-color: rgba(34,197,94,0.2); -fx-text-fill:#22C55E; -fx-background-radius: 6;");
        }


        // Rent Button
        Button rentBtn = new Button(car.isAvailable() ? "Rent Now" : "Book for Later");
        rentBtn.setPrefWidth(220);
        rentBtn.setPrefHeight(40);
        rentBtn.setStyle(
                "-fx-background-color: linear-gradient(to right,#8B5CF6,#EC4899);" +
                        "-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:8;-fx-cursor:hand;"
        );

// ✅ Even rented cars can open the description pane
        rentBtn.setOnAction(e -> {
            DescriptionPane descPane = new DescriptionPane(car, loggedInClient, db, stage);
            Scene descScene = new Scene(descPane, 1400, 900);
            stage.setScene(descScene);
        });



        // Open DescriptionPane when clicked
        rentBtn.setOnAction(e -> {
            DescriptionPane descPane = new DescriptionPane(car, loggedInClient, db, stage);
            Scene descScene = new Scene(descPane, 1400, 900);
            stage.setScene(descScene);
        });

        card.getChildren().addAll(carName, carId, priceBox, availability, rentBtn);
        return card;
    }

    // Navbar
    private HBox createNavbar() {
        HBox navbar = new HBox();
        navbar.setPadding(new Insets(20, 60, 20, 60));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setSpacing(20);
        navbar.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.95);" +
                        "-fx-border-color: rgba(255, 255, 255, 0.1);" +
                        "-fx-border-width: 0 0 1 0;"
        );

        Label logo = new Label("caRental");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        logo.setStyle("-fx-text-fill: linear-gradient(to right, #8B5CF6, #EC4899);");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeBtn = createNavButton("Home", false);
        Button aboutBtn = createNavButton("About Us", false);
        Button contactBtn = createNavButton("Contact Us", false);
        Button rentBtn = createNavButton("Rent a Car", true);
        Button myRentalBtn = createNavButton("Your History", false);

        homeBtn.setOnAction(e -> {
            HomeStage myRentalsStage = new HomeStage (stage, loggedInClient);
            stage.setScene(myRentalsStage.getScene());
        });

        myRentalBtn.setOnAction(e -> {
            MyRentalsStage myRentalsStage = new MyRentalsStage (stage, loggedInClient);
            stage.setScene(myRentalsStage.getScene());
        });

        aboutBtn.setOnAction(e -> {
            AboutUsStage aboutStage = new AboutUsStage(stage, loggedInClient);
            stage.setScene(aboutStage.getScene());
        });

        contactBtn.setOnAction(e -> {
            ContactUsStage contactStage = new ContactUsStage(stage, loggedInClient);
            stage.setScene(contactStage.getScene());
        });

        rentBtn.setOnAction(e -> {
            RentACarStage rentacar = new RentACarStage(stage, loggedInClient);
            stage.setScene(rentacar.getScene());
        });


        HBox userSection = new HBox(10);
        userSection.setAlignment(Pos.CENTER);

        Label welcomeLabel = new Label("Welcome, " + loggedInClient.getFname());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.2);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-size: 12px;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 8 16 8 16;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-color: #EF4444;" +
                        "-fx-border-radius: 6;"
        );
        logoutBtn.setOnAction(e -> {
            CarRentalLogin loginPage = new CarRentalLogin(stage);
            stage.setScene(loginPage.getScene());
        });

        userSection.getChildren().addAll(welcomeLabel, logoutBtn);
        navbar.getChildren().addAll(logo, spacer, homeBtn, aboutBtn, contactBtn, rentBtn,myRentalBtn ,userSection);

        return navbar;
    }


    private Button createNavButton(String text, boolean active) {
        Button btn = new Button(text);
        if (active) {
            btn.setStyle("-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899); -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 20 10 20;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 14px;");
            btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-text-fill: white; -fx-background-radius: 6;"));
            btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: rgba(255,255,255,0.8);"));
        }
        return btn;
    }
}