package com.example.carentalapp;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class AboutUsStage {

    private Stage stage;
    private Client loggedInClient;

    public AboutUsStage(Stage stage, Client client) {
        this.stage = stage;
        this.loggedInClient = client;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        // Top bar
        HBox navbar = createNavbar();
        root.setTop(navbar);

        // Main scroll content
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox mainContent = new VBox(50);
        mainContent.setPadding(new Insets(40, 60, 40, 60));
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setStyle("-fx-background-color: transparent;");

        VBox hero = createHeroSection();
        VBox story = createStorySection();
        FlowPane stats = createStatsSection();
        FlowPane missionVision = createMissionVisionSection();
        FlowPane team = createTeamSection();
        FlowPane values = createValuesSection();

        mainContent.getChildren().addAll(hero, story, stats, missionVision, team, values);
        scrollPane.setContent(mainContent);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1400, 900);

        // 🔄 Responsive behavior
        stage.widthProperty().addListener((obs, oldVal, newVal) -> {
            double w = newVal.doubleValue();
            if (w < 1100) {
                mainContent.setSpacing(25);
                mainContent.setPadding(new Insets(25));
            } else {
                mainContent.setSpacing(50);
                mainContent.setPadding(new Insets(40, 60, 40, 60));
            }
        });

        return scene;
    }

    // === NAVIGATION BAR ===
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
        Button aboutBtn = createNavButton("About Us", true);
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

    // === HERO SECTION ===
    private VBox createHeroSection() {
        VBox hero = new VBox(20);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(60, 0, 40, 0));

        Label title = new Label("About caRental");
        title.styleProperty().bind(stage.widthProperty().divide(30)
                .asString("-fx-font-size: %.0fpx; -fx-text-fill: white; -fx-font-weight: bold;"));

        Label subtitle = new Label("Your trusted partner in premium car rental services since 2015");
        subtitle.styleProperty().bind(stage.widthProperty().divide(70)
                .asString("-fx-font-size: %.0fpx; -fx-text-fill: rgba(255,255,255,0.7);"));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        hero.getChildren().addAll(title, subtitle);
        return hero;
    }

    // === STORY SECTION ===
    private VBox createStorySection() {
        VBox section = new VBox(20);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(30, 60, 30, 60));

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        box.maxWidthProperty().bind(stage.widthProperty().multiply(0.65));
        box.setStyle("-fx-background-color: rgba(30,41,59,0.5); -fx-background-radius: 20; -fx-border-color: rgba(139,92,246,0.3); -fx-border-radius: 20;");

        Label title = new Label("Our Story");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: #EC4899;");

        Label t1 = new Label(
                "Founded in 2015, caRental began with a simple vision: to make luxury car rentals accessible to everyone. " +
                        "What started as a small fleet of 5 vehicles has grown into one of the most trusted names in the industry."
        );
        Label t2 = new Label(
                "We pride ourselves on delivering exceptional experiences, maintaining a fleet of meticulously cared-for vehicles, " +
                        "and offering competitive prices without compromising on quality or service."
        );

        for (Label l : new Label[]{t1, t2}) {
            l.setWrapText(true);
            l.setTextAlignment(TextAlignment.CENTER);
            l.setStyle("-fx-text-fill: rgba(255,255,255,0.8); -fx-font-size: 16px;");
            l.maxWidthProperty().bind(stage.widthProperty().multiply(0.6));
        }

        box.getChildren().addAll(title, t1, t2);
        section.getChildren().add(box);
        return section;
    }

    // === STATS SECTION ===
    private FlowPane createStatsSection() {
        FlowPane section = new FlowPane();
        section.setHgap(25);
        section.setVgap(25);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40));
        section.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.9));

        section.getChildren().addAll(
                createStatBox("10,000+", "Happy Customers"),
                createStatBox("150+", "Premium Vehicles"),
                createStatBox("50+", "Global Locations"),
                createStatBox("9.8/10", "Customer Rating")
        );
        return section;
    }

    private VBox createStatBox(String number, String label) {
        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.maxWidthProperty().bind(stage.widthProperty().multiply(0.20));
        box.setStyle(
                "-fx-background-color: rgba(139,92,246,0.15);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(236,72,153,0.3);" +
                        "-fx-border-width: 1;"
        );

        Label num = new Label(number);
        num.setFont(Font.font("Arial", FontWeight.BOLD, 42));
        num.setStyle("-fx-text-fill: #EC4899;");

        Label txt = new Label(label);
        txt.setFont(Font.font("Arial", 16));
        txt.setStyle("-fx-text-fill: rgba(255,255,255,0.8);");

        box.getChildren().addAll(num, txt);
        return box;
    }

    // === MISSION / VISION ===
    private FlowPane createMissionVisionSection() {
        FlowPane section = new FlowPane();
        section.setHgap(40);
        section.setVgap(40);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40));
        section.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.9));

        section.getChildren().addAll(
                createMissionVisionBox("🎯", "Our Mission", "To provide exceptional experiences that exceed expectations, combining luxury, affordability, and outstanding service."),
                createMissionVisionBox("🚀", "Our Vision", "To become the world's most trusted car rental service through innovation, sustainability, and customer focus.")
        );
        return section;
    }

    private VBox createMissionVisionBox(String icon, String title, String desc) {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.maxWidthProperty().bind(stage.widthProperty().multiply(0.35));
        box.setStyle("-fx-background-color: rgba(30,41,59,0.6); -fx-background-radius: 18; -fx-border-color: rgba(139,92,246,0.3); -fx-border-radius: 18;");

        Label i = new Label(icon);
        i.setFont(Font.font(48));
        Label t = new Label(title);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        t.setStyle("-fx-text-fill: white;");
        Label d = new Label(desc);
        d.setWrapText(true);
        d.setTextAlignment(TextAlignment.CENTER);
        d.setStyle("-fx-text-fill: rgba(255,255,255,0.75); -fx-font-size: 15px;");
        box.getChildren().addAll(i, t, d);
        return box;
    }

    // === TEAM SECTION ===
    private FlowPane createTeamSection() {
        FlowPane section = new FlowPane();
        section.setHgap(30);
        section.setVgap(30);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40));
        section.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.9));

        section.getChildren().addAll(
                createTeamCard("👨‍💼", "Omar Yehya", "CEO & Founder"),
                createTeamCard("👩‍💼", "Sarah Mitchell", "Operations Manager"),
                createTeamCard("👨‍🔧", "Mikhael Yammine", "Fleet Manager"),
                createTeamCard("👩‍💻", "Emma Williams", "Customer Success Lead")
        );
        return section;
    }

    private VBox createTeamCard(String icon, String name, String role) {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(25));
        card.maxWidthProperty().bind(stage.widthProperty().multiply(0.18));
        card.setStyle("-fx-background-color: rgba(30,41,59,0.5); -fx-background-radius: 15; -fx-border-color: rgba(139,92,246,0.25); -fx-border-radius: 15;");

        Label i = new Label(icon);
        i.setFont(Font.font(60));
        Label n = new Label(name);
        n.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        n.setStyle("-fx-text-fill: white;");
        Label r = new Label(role);
        r.setFont(Font.font("Arial", 13));
        r.setStyle("-fx-text-fill: #EC4899;");
        r.setWrapText(true);
        r.setTextAlignment(TextAlignment.CENTER);

        card.getChildren().addAll(i, n, r);

        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: rgba(30,41,59,0.8); -fx-border-color: rgba(236,72,153,0.5);"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: rgba(30,41,59,0.5); -fx-border-color: rgba(139,92,246,0.25);"));
        return card;
    }

    // === VALUES SECTION ===
    private FlowPane createValuesSection() {
        FlowPane section = new FlowPane();
        section.setHgap(30);
        section.setVgap(30);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40, 40, 60, 40));
        section.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.9));

        section.getChildren().addAll(
                createValueBox("🏆", "Excellence", "Commitment to the highest quality standards"),
                createValueBox("🤝", "Trust", "Building lasting relationships with integrity"),
                createValueBox("💡", "Innovation", "Embracing technology for better service"),
                createValueBox("🌱", "Sustainability", "Eco-friendly practices for a better tomorrow")
        );
        return section;
    }

    private VBox createValueBox(String icon, String title, String desc) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.maxWidthProperty().bind(stage.widthProperty().multiply(0.20));
        box.setStyle("-fx-background-color: rgba(139,92,246,0.1); -fx-border-color: rgba(139,92,246,0.2); -fx-background-radius: 12;");

        Label i = new Label(icon);
        i.setFont(Font.font(40));
        Label t = new Label(title);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        t.setStyle("-fx-text-fill: white;");
        Label d = new Label(desc);
        d.setWrapText(true);
        d.setTextAlignment(TextAlignment.CENTER);
        d.setStyle("-fx-text-fill: rgba(255,255,255,0.7);");
        box.getChildren().addAll(i, t, d);
        return box;
    }
}
