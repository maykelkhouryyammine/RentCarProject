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

public class ContactUsStage {

    private Stage stage;
    private Client loggedInClient;

    public ContactUsStage(Stage stage, Client client) {
        this.stage = stage;
        this.loggedInClient = client;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        // ✅ Navbar
        HBox navbar = createNavbar();
        root.setTop(navbar);

        // ✅ Scrollable content
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox mainContent = new VBox(50);
        mainContent.setPadding(new Insets(40, 60, 40, 60));
        mainContent.setStyle("-fx-background-color: transparent;");
        mainContent.setAlignment(Pos.CENTER);

        VBox hero = createHeroSection();
        FlowPane contact = createContactSection(); // 🔄 responsive layout
        FlowPane quick = createQuickContactSection();
        VBox location = createLocationSection();
        VBox faq = createFAQSection();

        mainContent.getChildren().addAll(hero, contact, quick, location, faq);
        scrollPane.setContent(mainContent);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1400, 900);

        // ✅ Responsive padding / spacing
        stage.widthProperty().addListener((obs, oldVal, newVal) -> {
            double w = newVal.doubleValue();
            if (w < 1000) {
                mainContent.setSpacing(25);
                mainContent.setPadding(new Insets(25));
            } else {
                mainContent.setSpacing(50);
                mainContent.setPadding(new Insets(40, 60, 40, 60));
            }
        });

        return scene;
    }

    // === NAVBAR ===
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
        Button contactBtn = createNavButton("Contact Us", true);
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

    // === HERO ===
    private VBox createHeroSection() {
        VBox hero = new VBox(20);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(60, 0, 40, 0));

        Label title = new Label("Get In Touch");
        title.styleProperty().bind(stage.widthProperty().divide(30)
                .asString("-fx-font-size: %.0fpx; -fx-text-fill:white; -fx-font-weight:bold;"));

        Label subtitle = new Label("We're here to help and answer any question you might have");
        subtitle.styleProperty().bind(stage.widthProperty().divide(70)
                .asString("-fx-font-size: %.0fpx; -fx-text-fill:rgba(255,255,255,0.7);"));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        hero.getChildren().addAll(title, subtitle);
        return hero;
    }

    // === CONTACT SECTION ===
    private FlowPane createContactSection() {
        FlowPane section = new FlowPane();
        section.setHgap(40);
        section.setVgap(40);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40, 60, 40, 60));
        section.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.9));

        VBox form = createContactForm();
        VBox info = createContactInfo();

        section.getChildren().addAll(form, info);
        return section;
    }

    private VBox createContactForm() {
        VBox form = new VBox(20);
        form.maxWidthProperty().bind(stage.widthProperty().multiply(0.45));
        form.setPadding(new Insets(40));
        form.setStyle("-fx-background-color: rgba(30,41,59,0.6); -fx-background-radius:20; -fx-border-color: rgba(139,92,246,0.3); -fx-border-radius:20;");
        form.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Send us a Message");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setStyle("-fx-text-fill:white;");




        TextArea message = new TextArea();
        message.setPromptText("Your Message");
        styleField(message);
        message.setPrefHeight(120);

        Button send = new Button("Send Message");
        send.setPrefHeight(50);
        send.prefWidthProperty().bind(stage.widthProperty().multiply(0.35));
        send.setStyle("-fx-background-color: linear-gradient(to right,#8B5CF6,#EC4899); -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:10;");

        send.setOnAction(e -> {
            String msg = message.getText().trim();

            if (msg.isEmpty()) {
                showAlert("Error", "Please fill in all fields", Alert.AlertType.ERROR);
            } else {
                Databse db = new Databse();
                boolean success = db.sendMessage(loggedInClient.getEmail(), msg);

                if (success) {
                    showAlert("Success", "Your message has been sent successfully!", Alert.AlertType.INFORMATION);
                    message.clear();
                } else {
                    showAlert("Error", "Failed to send your message. Please try again.", Alert.AlertType.ERROR);
                }
            }
        });


        form.getChildren().addAll(title, message, send);
        return form;
    }

    private void styleField(Control field) {
        if (field instanceof TextField || field instanceof TextArea) {
            field.setStyle(" -fx-background-color: rgba(255,255,255,0.1);"+
            "-fx-text-fill: white;"+
          "  -fx-prompt-text-fill: rgba(255,255,255,0.6);"+
           " -fx-background-radius: 10;"+
            "fx-border-color: rgba(255,255,255,0.3);"+
            "-fx-border-radius: 10;"+
            "-fx-padding: 12;"+
            "-fx-font-size: 14px");
            ((TextInputControl) field).setStyle("-fx-control-inner-background: transparent; -fx-text-fill: white;");
        }
    }


    private VBox createContactInfo() {
        VBox info = new VBox(30);
        info.maxWidthProperty().bind(stage.widthProperty().multiply(0.35));
        info.setPadding(new Insets(40));
        info.setStyle("-fx-background-color: rgba(30,41,59,0.6); -fx-background-radius:20; -fx-border-color: rgba(139,92,246,0.3); -fx-border-radius:20;");

        Label title = new Label("Contact Information");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setStyle("-fx-text-fill:white;");

        VBox phone = createInfoItem("📞", "Phone", "+1 (555) 123-4567");
        VBox mail = createInfoItem("📧", "Email", "support@carental.com");
        VBox addr = createInfoItem("📍", "Address", "123 Luxury Drive\nBeirut, Lebanon");

        info.getChildren().addAll(title, phone, mail, addr);
        return info;
    }

    private VBox createInfoItem(String icon, String label, String value) {
        VBox box = new VBox(8);
        HBox head = new HBox(10);
        head.setAlignment(Pos.CENTER_LEFT);
        Label i = new Label(icon);
        i.setFont(Font.font(22));
        Label l = new Label(label);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        l.setStyle("-fx-text-fill:#EC4899;");
        head.getChildren().addAll(i, l);
        Label val = new Label(value);
        val.setStyle("-fx-text-fill:rgba(255,255,255,0.8); -fx-font-size:14px;");
        val.setWrapText(true);
        box.getChildren().addAll(head, val);
        return box;
    }

    // === QUICK CONTACT ===
    private FlowPane createQuickContactSection() {
        FlowPane section = new FlowPane();
        section.setHgap(30);
        section.setVgap(30);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40));
        section.prefWrapLengthProperty().bind(stage.widthProperty().multiply(0.9));

        section.getChildren().addAll(
                createQuickContactCard("📱", "Call Us Now", "+1 (555) 123-4567", "Available 24/7 for emergencies"),
                createQuickContactCard("💬", "Live Chat", "Start Chat", "Get instant support online"),
                createQuickContactCard("📲", "WhatsApp", "+1 (555) 987-6543", "Quick responses on mobile")
        );
        return section;
    }

    private VBox createQuickContactCard(String icon, String title, String value, String desc) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.maxWidthProperty().bind(stage.widthProperty().multiply(0.25));
        card.setStyle("-fx-background-color: rgba(139,92,246,0.1); -fx-background-radius:15; -fx-border-color:rgba(139,92,246,0.3); -fx-border-radius:15;");

        Label ic = new Label(icon);
        ic.setFont(Font.font(48));
        Label t = new Label(title);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        t.setStyle("-fx-text-fill:white;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill:#EC4899; -fx-font-weight:bold;");
        Label d = new Label(desc);
        d.setStyle("-fx-text-fill:rgba(255,255,255,0.7); -fx-font-size:13px;");
        d.setWrapText(true);
        card.getChildren().addAll(ic, t, val, d);
        return card;
    }

    // === LOCATION SECTION ===
    private VBox createLocationSection() {
        VBox box = new VBox(25);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        Label title = new Label("Visit Our Showroom");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill:white;");
        Label map = new Label("🗺️");
        map.setFont(Font.font(80));
        Label addr = new Label("123 Luxury Drive, Downtown\nBeirut, Lebanon");
        addr.setStyle("-fx-text-fill:rgba(255,255,255,0.7); -fx-font-size:16px;");
        Button dir = new Button("Get Directions");
        dir.setStyle("-fx-background-color:linear-gradient(to right,#8B5CF6,#EC4899); -fx-text-fill:white; -fx-font-weight:bold; -fx-background-radius:8; -fx-padding:12 30;");
        box.getChildren().addAll(title, map, addr, dir);
        return box;
    }

    // === FAQ SECTION ===
    private VBox createFAQSection() {
        VBox section = new VBox(25);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(40, 80, 60, 80));
        Label title = new Label("Frequently Asked Questions");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill:white;");
        VBox faq = new VBox(15);
        faq.maxWidthProperty().bind(stage.widthProperty().multiply(0.8));
        faq.getChildren().addAll(
                createFAQ("What documents do I need?", "Valid license, ID, and credit card."),
                createFAQ("Can I cancel?", "Free cancellation up to 24h before."),
                createFAQ("Is insurance included?", "Yes, comprehensive coverage is included.")
        );
        section.getChildren().addAll(title, faq);
        return section;
    }

    private VBox createFAQ(String q, String a) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.setStyle("-fx-background-color: rgba(30,41,59,0.5); -fx-background-radius:12; -fx-border-color:rgba(139,92,246,0.3); -fx-border-radius:12;");
        Label Q = new Label("Q: " + q);
        Q.setStyle("-fx-text-fill:#EC4899; -fx-font-weight:bold;");
        Label A = new Label("A: " + a);
        A.setStyle("-fx-text-fill:rgba(255,255,255,0.75);");
        box.getChildren().addAll(Q, A);
        return box;
    }

    private void showAlert(String t, String msg, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(t);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
