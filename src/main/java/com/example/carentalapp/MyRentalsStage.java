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
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class MyRentalsStage {

    private Stage stage;
    private Client client;
    private Databse db;
    private FlowPane rentalsContainer;
    private ComboBox<String> filterBox;
    private Label statsLabel;

    private ArrayList<Rentalinfo> allRentals;

    public MyRentalsStage(Stage stage, Client client) {
        this.stage = stage;
        this.client = client;
        this.db = new Databse();
        this.allRentals = db.fetchClientRentals(client.getEmail());
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0A0E1A;");

        // Navbar
        HBox navbar = createNavbar();
        root.setTop(navbar);

        // Main Content
        VBox mainContent = new VBox(35);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(50, 70, 50, 70));

        VBox headerSection = createHeaderSection();
        HBox statsRow = createStatsRow();
        HBox filterSection = createFilterSection();

        rentalsContainer = new FlowPane();
        rentalsContainer.setAlignment(Pos.CENTER);
        rentalsContainer.setHgap(35);
        rentalsContainer.setVgap(35);
        rentalsContainer.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.85));

        // Display all rentals initially
        displayRentals(allRentals);

        mainContent.getChildren().addAll(headerSection, statsRow, filterSection, rentalsContainer);

        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #0A0E1A; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        root.setCenter(scrollPane);

        return new Scene(root, 1400, 900);
    }

    private VBox createHeaderSection() {
        VBox header = new VBox(12);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(30, 40, 30, 40));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, rgba(139, 92, 246, 0.15), rgba(236, 72, 153, 0.15));" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 20;"
        );

        Label title = new Label("🚗 My Rental History");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 42));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Track and manage all your car rental experiences");
        subtitle.setFont(Font.font("Arial", FontWeight.NORMAL, 15));
        subtitle.setStyle("-fx-text-fill: rgba(255,255,255,0.65);");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private HBox createStatsRow() {
        HBox statsRow = new HBox(25);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.setPadding(new Insets(0, 0, 10, 0));

        LocalDate today = LocalDate.now();

        long activeCount = allRentals.stream()
                .filter(r -> !today.isBefore(r.getStartDate()) && !today.isAfter(r.getEndDate()))
                .count();

        long completedCount = allRentals.stream()
                .filter(r -> today.isAfter(r.getEndDate()))
                .count();

        long upcomingCount = allRentals.stream()
                .filter(r -> today.isBefore(r.getStartDate()))
                .count();

        double totalSpent = allRentals.stream()
                .mapToDouble(Rentalinfo::getTotalAmount)
                .sum();

        statsRow.getChildren().addAll(
                createStatCard("Total Rentals", String.valueOf(allRentals.size()), "#8B5CF6", "📊"),
                createStatCard("Active", String.valueOf(activeCount), "#22C55E", "✅"),
                createStatCard("Completed", String.valueOf(completedCount), "#F59E0B", "⭐"),
                createStatCard("Upcoming", String.valueOf(upcomingCount), "#3B82F6", "🕓"),
                createStatCard("Total Spent", "$" + String.format("%.0f", totalSpent), "#EC4899", "💰")
        );

        return statsRow;
    }

    private VBox createStatCard(String label, String value, String accentColor, String emoji) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20, 25, 20, 25));
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + accentColor + "40;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 15;"
        );

        Label emojiLabel = new Label(emoji);
        emojiLabel.setFont(Font.font(24));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        valueLabel.setStyle("-fx-text-fill: " + accentColor + ";");

        Label labelText = new Label(label);
        labelText.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        labelText.setStyle("-fx-text-fill: rgba(255,255,255,0.7);");

        card.getChildren().addAll(emojiLabel, valueLabel, labelText);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.9);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + accentColor + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;" +
                        "-fx-cursor: hand;"
        ));
        card.setOnMouseExited(e -> card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: " + accentColor + "40;" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 15;"
        ));
        return card;
    }

    private HBox createFilterSection() {
        HBox filterSection = new HBox(20);
        filterSection.setAlignment(Pos.CENTER_LEFT);
        filterSection.setPadding(new Insets(10, 0, 0, 0));

        Label filterLabel = new Label("Filter by:");
        filterLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        filterLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.8);");

        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All Rentals", "Currently Rented", "Past Rentals", "Upcoming Rentals");
        filterBox.setValue("All Rentals");
        filterBox.setPrefWidth(220);
        filterBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.7);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;"
        );
        filterBox.setOnAction(e -> applyFilter());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statsLabel = new Label("Showing " + allRentals.size() + " rentals");
        statsLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        statsLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.6);");

        filterSection.getChildren().addAll(filterLabel, filterBox, spacer, statsLabel);
        return filterSection;
    }

    private void applyFilter() {
        String selected = filterBox.getValue();
        LocalDate today = LocalDate.now();

        ArrayList<Rentalinfo> filtered;

        switch (selected) {
            case "Currently Rented":
                filtered = allRentals.stream()
                        .filter(r -> !today.isBefore(r.getStartDate()) && !today.isAfter(r.getEndDate()))
                        .collect(Collectors.toCollection(ArrayList::new));
                break;
            case "Past Rentals":
                filtered = allRentals.stream()
                        .filter(r -> today.isAfter(r.getEndDate()))
                        .collect(Collectors.toCollection(ArrayList::new));
                break;
            case "Upcoming Rentals":
                filtered = allRentals.stream()
                        .filter(r -> today.isBefore(r.getStartDate()))
                        .collect(Collectors.toCollection(ArrayList::new));
                break;
            default:
                filtered = allRentals;
                break;
        }

        statsLabel.setText("Showing " + filtered.size() + " rentals");
        displayRentals(filtered);
    }

    private void displayRentals(ArrayList<Rentalinfo> rentals) {
        rentalsContainer.getChildren().clear();

        if (rentals.isEmpty()) {
            VBox emptyState = new VBox(20);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setPadding(new Insets(60));

            Label emptyIcon = new Label("🔍");
            emptyIcon.setFont(Font.font(60));

            Label emptyLabel = new Label("No rentals found");
            emptyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
            emptyLabel.setStyle("-fx-text-fill: white;");

            Label emptySubtext = new Label("Try adjusting your filter to see more results");
            emptySubtext.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
            emptySubtext.setStyle("-fx-text-fill: rgba(255,255,255,0.5);");

            emptyState.getChildren().addAll(emptyIcon, emptyLabel, emptySubtext);
            rentalsContainer.getChildren().add(emptyState);
            return;
        }

        for (Rentalinfo r : rentals) {
            rentalsContainer.getChildren().add(createRentalCard(r));
        }
    }

    private VBox createRentalCard(Rentalinfo r) {
        VBox card = new VBox(0);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPrefWidth(370);
        card.setMaxWidth(370);
        card.setStyle(
                "-fx-background-color: rgba(20, 27, 45, 0.8);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.25);" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 18;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(139, 92, 246, 0.3));
        shadow.setRadius(20);
        shadow.setSpread(0.2);
        card.setEffect(shadow);

        // Image Container
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefHeight(200);
        imageContainer.setStyle("-fx-background-color: rgba(30, 41, 59, 0.5); -fx-background-radius: 18 18 0 0;");

        ImageView img = new ImageView();
        try {
            Image image = new Image(r.getCarImage(), 370, 200, false, true);
            img.setImage(image);
        } catch (Exception e) {
            img.setImage(new Image("https://via.placeholder.com/370x200?text=No+Image"));
        }

        Rectangle clip = new Rectangle(370, 200);
        clip.setArcWidth(18);
        clip.setArcHeight(18);
        img.setClip(clip);
        imageContainer.getChildren().add(img);

        // Status Badge
        LocalDate today = LocalDate.now();
        Label statusBadge = new Label();
        statusBadge.setPadding(new Insets(6, 14, 6, 14));
        statusBadge.setStyle("-fx-background-radius: 20; -fx-font-size: 11px; -fx-font-weight: bold;");

        if (!today.isBefore(r.getStartDate()) && !today.isAfter(r.getEndDate())) {
            statusBadge.setText("🚗 ACTIVE");
            statusBadge.setStyle(statusBadge.getStyle() + "-fx-background-color: rgba(34,197,94,0.9); -fx-text-fill: white;");
        } else if (today.isAfter(r.getEndDate())) {
            statusBadge.setText("✓ COMPLETED");
            statusBadge.setStyle(statusBadge.getStyle() + "-fx-background-color: rgba(245,158,11,0.9); -fx-text-fill: white;");
        } else {
            statusBadge.setText("⏰ UPCOMING");
            statusBadge.setStyle(statusBadge.getStyle() + "-fx-background-color: rgba(59,130,246,0.9); -fx-text-fill: white;");
        }

        StackPane.setAlignment(statusBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(statusBadge, new Insets(15, 15, 0, 0));
        imageContainer.getChildren().add(statusBadge);

        // Content Section
        VBox content = new VBox(16);
        content.setPadding(new Insets(22, 22, 24, 22));

        Label carName = new Label(r.getBrand() + " " + r.getModel());
        carName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        carName.setStyle("-fx-text-fill: white;");

        // Date info
        HBox dateBox = new HBox(10);
        dateBox.setAlignment(Pos.CENTER_LEFT);

        Label dateIcon = new Label("📅");
        VBox dateInfo = new VBox(4);
        Label dates = new Label(r.getStartDate() + "  →  " + r.getEndDate());
        dates.setStyle("-fx-text-fill: rgba(255,255,255,0.85);");
        long days = ChronoUnit.DAYS.between(r.getStartDate(), r.getEndDate()) + 1;
        Label duration = new Label(days + " day" + (days > 1 ? "s" : ""));
        duration.setStyle("-fx-text-fill: rgba(255,255,255,0.5);");
        dateInfo.getChildren().addAll(dates, duration);
        dateBox.getChildren().addAll(dateIcon, dateInfo);

        // Divider
        Region divider = new Region();
        divider.setPrefHeight(1);
        divider.setStyle("-fx-background-color: rgba(139, 92, 246, 0.2);");

        // Price
        HBox priceBox = new HBox();
        priceBox.setAlignment(Pos.CENTER_LEFT);

        VBox priceInfo = new VBox(2);
        Label priceLabel = new Label("Total Amount");
        priceLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.5);");
        Label price = new Label("$" + String.format("%.2f", r.getTotalAmount()));
        price.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        price.setStyle("-fx-text-fill: #EC4899;");
        priceInfo.getChildren().addAll(priceLabel, price);

        Region priceSpacer = new Region();
        HBox.setHgrow(priceSpacer, Priority.ALWAYS);

        Label perDay = new Label("$" + String.format("%.0f", r.getPricePerDay()) + "/day");
        perDay.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        perDay.setStyle("-fx-text-fill: rgba(139, 92, 246, 0.8);");

        priceBox.getChildren().addAll(priceInfo, priceSpacer, perDay);
        content.getChildren().addAll(carName, dateBox, divider, priceBox);
        card.getChildren().addAll(imageContainer, content);

        // Hover animation
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: rgba(30,41,59,0.95); -fx-background-radius:18; -fx-border-color:rgba(139,92,246,0.6); -fx-border-width:2; -fx-border-radius:18;");
            card.setTranslateY(-5);
        });
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: rgba(20,27,45,0.8); -fx-background-radius:18; -fx-border-color:rgba(139,92,246,0.25); -fx-border-width:1.5; -fx-border-radius:18;");
            card.setTranslateY(0);
        });

        return card;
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

    private HBox createNavbar() {
        HBox navbar = new HBox();
        navbar.setPadding(new Insets(20, 60, 20, 60));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setSpacing(20);
        navbar.setStyle("-fx-background-color: rgba(15,23,42,0.98); -fx-border-color: rgba(139,92,246,0.2); -fx-border-width: 0 0 1 0;");

        Label logo = new Label("caRental");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        logo.setStyle("-fx-text-fill: linear-gradient(to right, #8B5CF6, #EC4899);");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeBtn = createNavButton("Home", false);
        Button aboutBtn = createNavButton("About Us", false);
        Button contactBtn = createNavButton("Contact Us", false);
        Button rentBtn = createNavButton("Rent a Car", false);
        Button myRentalBtn = createNavButton("Your History", true);

        homeBtn.setOnAction(e -> stage.setScene(new HomeStage(stage, client).getScene()));
        myRentalBtn.setOnAction(e -> stage.setScene(new MyRentalsStage(stage, client).getScene()));
        aboutBtn.setOnAction(e -> stage.setScene(new AboutUsStage(stage, client).getScene()));
        contactBtn.setOnAction(e -> stage.setScene(new ContactUsStage(stage, client).getScene()));
        rentBtn.setOnAction(e -> stage.setScene(new RentACarStage(stage, client).getScene()));

        HBox userSection = new HBox(10);
        userSection.setAlignment(Pos.CENTER);

        Label welcomeLabel = new Label("Welcome, " + client.getFname());
        welcomeLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: rgba(239,68,68,0.2); -fx-text-fill: #EF4444; -fx-font-size: 12px; -fx-border-color: #EF4444; -fx-background-radius: 6; -fx-border-radius: 6;");
        logoutBtn.setOnAction(e -> stage.setScene(new CarRentalLogin(stage).getScene()));

        userSection.getChildren().addAll(welcomeLabel, logoutBtn);
        navbar.getChildren().addAll(logo, spacer, homeBtn, aboutBtn, contactBtn, rentBtn, myRentalBtn, userSection);
        return navbar;
    }
}
