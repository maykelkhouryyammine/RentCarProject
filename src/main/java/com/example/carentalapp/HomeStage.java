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

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class HomeStage {

    private Stage stage;
    private Client loggedInClient;
    private Databse db;

    public HomeStage(Stage stage, Client client) {
        this.stage = stage;
        this.loggedInClient = client;
        this.db = new Databse();
    }

    // ✅ Create the Car Card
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

        ImageView carImage = new ImageView();
        try {
            Image image = new Image(car.getImage(), 350, 200, false, true); // fixed size
            carImage.setImage(image);
            carImage.setFitWidth(350);
            carImage.setFitHeight(200);
            carImage.setPreserveRatio(false); // force exact dimensions
            carImage.setSmooth(true);
            carImage.setCache(true);
            carImage.setStyle("-fx-background-radius: 12; -fx-border-radius: 12;");
            card.getChildren().add(carImage);
        } catch (Exception e) {
            Label fallback = new Label("🚗");
            fallback.setFont(Font.font(80));
            card.getChildren().add(fallback);
        }


        Label carName = new Label(car.getBrand() + " " + car.getModel());
        carName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        carName.setStyle("-fx-text-fill: white;");

        HBox priceBox = new HBox(8);
        priceBox.setAlignment(Pos.CENTER);
        Label price = new Label("$" + String.format("%.0f", car.getPricePerDay()));
        price.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        price.setStyle("-fx-text-fill: #EC4899;");
        Label perDay = new Label("/ day");
        perDay.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        perDay.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6);");
        priceBox.getChildren().addAll(price, perDay);

        Label availability = new Label(car.isAvailable() ? "✓ Available" : "✗ Rented");
        availability.setStyle(
                car.isAvailable()
                        ? "-fx-background-color: rgba(34,197,94,0.2); -fx-text-fill:#22C55E;"
                        : "-fx-background-color: rgba(239,68,68,0.2); -fx-text-fill:#EF4444;"
        );

        Button rentBtn = new Button("Discover More");
        rentBtn.setPrefWidth(220);
        rentBtn.setStyle(
                "-fx-background-color: linear-gradient(to right,#8B5CF6,#EC4899);" +
                        "-fx-text-fill:white;-fx-font-weight:bold;-fx-background-radius:8;"
        );
        rentBtn.setOnAction(e -> {
            RentACarStage myRentalsStage = new RentACarStage (stage, loggedInClient);
            stage.setScene(myRentalsStage.getScene());
        });

        card.getChildren().addAll(carName, priceBox, availability, rentBtn);

        return card;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        HBox navbar = createNavbar();
        root.setTop(navbar);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox mainContent = new VBox(40);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(40, 60, 40, 60));
        mainContent.setStyle("-fx-background-color: transparent;");

        VBox heroSection = createHeroSection();
        VBox carsSection = createFeaturedCarsSection();
        HBox whyChooseUs = createWhyChooseUsSection();

        mainContent.getChildren().addAll(heroSection, carsSection, whyChooseUs);
        scrollPane.setContent(mainContent);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1400, 900);

        stage.widthProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.doubleValue() < 1000) {
                mainContent.setSpacing(25);
                mainContent.setPadding(new Insets(20));
            } else {
                mainContent.setSpacing(40);
                mainContent.setPadding(new Insets(40, 60, 40, 60));
            }
        });

        return scene;
    }

    // ✅ Navbar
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

        Button homeBtn = createNavButton("Home", true);
        Button aboutBtn = createNavButton("About Us", false);
        Button contactBtn = createNavButton("Contact Us", false);
        Button rentBtn = createNavButton("Rent a Car", false);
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

    // ✅ Hero Section
    private VBox createHeroSection() {
        VBox hero = new VBox(20);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(60, 0, 60, 0));

        Label title = new Label("Drive Your Dream Car Today");
        title.setStyle("-fx-text-fill: white;");
        title.styleProperty().bind(stage.widthProperty().divide(30)
                .asString("-fx-font-size: %.0fpx; -fx-text-fill: white; -fx-font-weight: bold;"));

        Label subtitle = new Label("Premium vehicles at unbeatable prices. Experience luxury on the road.");
        subtitle.styleProperty().bind(stage.widthProperty().divide(70)
                .asString("-fx-font-size: %.0fpx; -fx-text-fill: rgba(255, 255, 255, 0.7);"));

        Button exploreBtn = new Button("Explore Our Fleet");

        exploreBtn.setOnAction(e -> {
            RentACarStage rentacar = new RentACarStage(stage, loggedInClient);
            stage.setScene(rentacar.getScene());
        });
        exploreBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 15 40 15 40;" +
                        "-fx-cursor: hand;"
        );
        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#EC4899"));
        glow.setRadius(20);
        exploreBtn.setEffect(glow);

        hero.getChildren().addAll(title, subtitle, exploreBtn);
        return hero;
    }

    // ✅ Read CSV
    private ArrayList<String> readImageLinksFromCSV(String filePath) {
        ArrayList<String> imageLinks = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    // Extract filename only (e.g. "car1.jpg")
                    String fileName = line.substring(line.lastIndexOf("\\") + 1)
                            .substring(line.lastIndexOf("/") + 1);
                    imageLinks.add(fileName);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("❌ Error reading CSV file: " + e.getMessage());
        }
        return imageLinks;
    }

    // ✅ Featured Cars Section (filtered by CSV)
    private VBox createFeaturedCarsSection() {
        VBox section = new VBox(30);
        section.setAlignment(Pos.CENTER);

        Label sectionTitle = new Label("Featured Vehicles");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        sectionTitle.setStyle("-fx-text-fill: white;");

        Label sectionSubtitle = new Label("Handpicked luxury cars for your next adventure");
        sectionSubtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        sectionSubtitle.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6);");

        ArrayList<Car> cars = db.fetchCars();
        ArrayList<String> csvImages = readImageLinksFromCSV("C:\\Users\\Administrator\\Desktop\\CarRentalPhotos\\MainPhotos.csv");

        ArrayList<Car> filteredCars = new ArrayList<>();
        for (Car car : cars) {
            String carFileName = car.getImage().substring(car.getImage().lastIndexOf("\\") + 1)
                    .substring(car.getImage().lastIndexOf("/") + 1);
            if (csvImages.contains(carFileName)) {
                filteredCars.add(car);
            }
        }

        FlowPane carsContainer = new FlowPane();
        carsContainer.setHgap(30);
        carsContainer.setVgap(30);
        carsContainer.setAlignment(Pos.CENTER);
        carsContainer.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.85));

        for (Car car : filteredCars) {
            carsContainer.getChildren().add(createCarCard(car));
        }

        section.getChildren().addAll(sectionTitle, sectionSubtitle, carsContainer);
        return section;
    }

    // ✅ Why Choose Us
    private HBox createWhyChooseUsSection() {
        HBox section = new HBox(40);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(60, 0, 40, 0));

        VBox f1 = createFeatureBox("⚡", "Fast Booking", "Quick and easy online reservation system");
        VBox f2 = createFeatureBox("💎", "Premium Fleet", "Luxury vehicles maintained to perfection");
        VBox f3 = createFeatureBox("🛡️", "Full Insurance", "Comprehensive coverage included");
        VBox f4 = createFeatureBox("💰", "Best Prices", "Competitive rates guaranteed");

        section.getChildren().addAll(f1, f2, f3, f4);
        return section;
    }

    private VBox createFeatureBox(String icon, String title, String desc) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.setMaxWidth(250);
        box.setStyle(
                "-fx-background-color: rgba(139,92,246,0.1);" +
                        "-fx-background-radius:12;" +
                        "-fx-border-color: rgba(139,92,246,0.2);" +
                        "-fx-border-width:1;"
        );

        Label iconLbl = new Label(icon);
        iconLbl.setFont(Font.font(40));
        Label tLbl = new Label(title);
        tLbl.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        tLbl.setStyle("-fx-text-fill:white;");
        Label dLbl = new Label(desc);
        dLbl.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        dLbl.setStyle("-fx-text-fill: rgba(255,255,255,0.6);");
        dLbl.setWrapText(true);
        dLbl.setMaxWidth(220);
        box.getChildren().addAll(iconLbl, tLbl, dLbl);
        return box;
    }
}
