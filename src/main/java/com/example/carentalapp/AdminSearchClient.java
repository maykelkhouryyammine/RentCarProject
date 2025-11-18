package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class AdminSearchClient {

    private Stage stage;
    private Admin loggedInAdmin;
    private BorderPane mainLayout;
    private VBox contentArea;
    private ArrayList<Client> allClients; // Store all clients for filtering

    // Filter fields
    private TextField emailFilter;
    private TextField fnameFilter;
    private TextField lnameFilter;

    public AdminSearchClient(Stage stage, Admin admin) {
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

        // Show all clients view
        showAllClientsView();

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

                case "Search Car":
                    stage.setScene(new AdminSearchCar(stage,loggedInAdmin).getScene());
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
                    showAllClientsView();
                    break;

                case "Create Admin":
                    CreateAdmin ca=new CreateAdmin(stage,loggedInAdmin);
                    stage.setScene(ca.getScene());

                case "Edit Admin":
                    EditAdmin ea=new EditAdmin(stage,loggedInAdmin);
                    stage.setScene(ea.getScene());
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

        Label filterTitle = new Label("🔎 Filter Clients");
        filterTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        filterTitle.setStyle("-fx-text-fill: white;");

        GridPane filterGrid = new GridPane();
        filterGrid.setHgap(20);
        filterGrid.setVgap(15);
        filterGrid.setMaxWidth(850);

        // Email Filter
        Label emailLabel = new Label("📧 Email:");
        emailLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        emailFilter = new TextField();
        emailFilter.setPromptText("Search by email...");
        emailFilter.setPrefWidth(250);
        styleTextField(emailFilter);
        emailFilter.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // First Name Filter
        Label fnameLabel = new Label("👤 First Name:");
        fnameLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        fnameFilter = new TextField();
        fnameFilter.setPromptText("Search by first name...");
        fnameFilter.setPrefWidth(250);
        styleTextField(fnameFilter);
        fnameFilter.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // Last Name Filter
        Label lnameLabel = new Label("👤 Last Name:");
        lnameLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        lnameFilter = new TextField();
        lnameFilter.setPromptText("Search by last name...");
        lnameFilter.setPrefWidth(250);
        styleTextField(lnameFilter);
        lnameFilter.textProperty().addListener((obs, old, newVal) -> applyFilters());

        // Add to grid
        filterGrid.add(emailLabel, 0, 0);
        filterGrid.add(emailFilter, 0, 1);
        filterGrid.add(fnameLabel, 1, 0);
        filterGrid.add(fnameFilter, 1, 1);
        filterGrid.add(lnameLabel, 2, 0);
        filterGrid.add(lnameFilter, 2, 1);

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
            emailFilter.clear();
            fnameFilter.clear();
            lnameFilter.clear();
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

    // === APPLY FILTERS ===
    private void applyFilters() {
        String emailText = emailFilter.getText().toLowerCase().trim();
        String fnameText = fnameFilter.getText().toLowerCase().trim();
        String lnameText = lnameFilter.getText().toLowerCase().trim();

        ArrayList<Client> filteredClients = allClients.stream()
                .filter(client -> {
                    boolean matchesEmail = emailText.isEmpty() ||
                            client.getEmail().toLowerCase().contains(emailText);
                    boolean matchesFname = fnameText.isEmpty() ||
                            client.getFname().toLowerCase().contains(fnameText);
                    boolean matchesLname = lnameText.isEmpty() ||
                            client.getLname().toLowerCase().contains(lnameText);
                    return matchesEmail && matchesFname && matchesLname;
                })
                .collect(Collectors.toCollection(ArrayList::new));

        updateClientsDisplay(filteredClients);
    }

    // === ALL CLIENTS VIEW ===
    private void showAllClientsView() {
        contentArea.getChildren().clear();

        Label title = new Label("🔍 All Clients");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        // Fetch all clients from database
        Databse db = new Databse();
        allClients = db.fetchClients();

        // Create filter panel
        VBox filterPanel = createFilterPanel();

        // Create clients container
        VBox clientsContainer = new VBox(15);
        clientsContainer.setMaxWidth(900);
        clientsContainer.setAlignment(Pos.TOP_CENTER);
        clientsContainer.setId("clientsContainer"); // For easy reference

        if (allClients.isEmpty()) {
            Label noClients = new Label("No clients found in the database.");
            noClients.setStyle("-fx-text-fill: rgba(255,255,255,0.6); -fx-font-size: 16px;");
            clientsContainer.getChildren().add(noClients);
        } else {
            for (Client client : allClients) {
                VBox clientCard = createClientCard(client);
                clientsContainer.getChildren().add(clientCard);
            }
        }

        contentArea.getChildren().addAll(title, filterPanel, clientsContainer);
    }

    // === UPDATE CLIENTS DISPLAY ===
    private void updateClientsDisplay(ArrayList<Client> clients) {
        // Find the clients container
        VBox clientsContainer = null;
        for (var node : contentArea.getChildren()) {
            if (node.getId() != null && node.getId().equals("clientsContainer")) {
                clientsContainer = (VBox) node;
                break;
            }
        }

        if (clientsContainer == null) return;

        clientsContainer.getChildren().clear();

        if (clients.isEmpty()) {
            Label noClients = new Label("No clients match your filter criteria.");
            noClients.setStyle("-fx-text-fill: rgba(255,255,255,0.6); -fx-font-size: 16px;");
            clientsContainer.getChildren().add(noClients);
        } else {
            for (Client client : clients) {
                VBox clientCard = createClientCard(client);
                clientsContainer.getChildren().add(clientCard);
            }
        }
    }

    // === CLIENT CARD ===
    private VBox createClientCard(Client client) {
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

        // Client Info Grid
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(40);
        infoGrid.setVgap(12);

        Label emailLabel = new Label("📧 Email:");
        emailLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label emailValue = new Label(client.getEmail());
        emailValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label fnameLabel = new Label("👤 First Name:");
        fnameLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label fnameValue = new Label(client.getFname());
        fnameValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label lnameLabel = new Label("👤 Last Name:");
        lnameLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label lnameValue = new Label(client.getLname());
        lnameValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        Label passwordLabel = new Label("🔒 Password:");
        passwordLabel.setStyle("-fx-text-fill: rgba(139, 92, 246, 1); -fx-font-weight: bold; -fx-font-size: 14px;");
        Label passwordValue = new Label("••••••••");
        passwordValue.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        infoGrid.add(emailLabel, 0, 0);
        infoGrid.add(emailValue, 1, 0);
        infoGrid.add(fnameLabel, 0, 1);
        infoGrid.add(fnameValue, 1, 1);
        infoGrid.add(lnameLabel, 2, 0);
        infoGrid.add(lnameValue, 3, 0);
        infoGrid.add(passwordLabel, 2, 1);
        infoGrid.add(passwordValue, 3, 1);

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
        viewRentalsBtn.setOnAction(e -> showClientRentals(client));

        card.getChildren().addAll(infoGrid, viewRentalsBtn);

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

    // === CLIENT RENTALS VIEW ===
    private void showClientRentals(Client client) {
        contentArea.getChildren().clear();

        // Back button
        Button backBtn = new Button("← Back to All Clients");
        backBtn.setStyle(
                "-fx-background-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 10 20;" +
                        "-fx-cursor: hand;"
        );
        backBtn.setOnAction(e -> showAllClientsView());

        Label title = new Label("📊 Rental History - " + client.getFname() + " " + client.getLname());
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: white;");

        Label emailLabel = new Label("Email: " + client.getEmail());
        emailLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 16px;");

        // Fetch rentals from database
        Databse db = new Databse();
        ArrayList<Rentalinfo> rentals = db.fetchClientRentals(client.getEmail());

        VBox rentalsContainer = new VBox(15);
        rentalsContainer.setMaxWidth(1000);
        rentalsContainer.setAlignment(Pos.TOP_CENTER);

        if (rentals.isEmpty()) {
            Label noRentals = new Label("No rental history found for this client.");
            noRentals.setStyle("-fx-text-fill: rgba(255,255,255,0.6); -fx-font-size: 16px;");
            rentalsContainer.getChildren().add(noRentals);
        } else {
            for (Rentalinfo rental : rentals) {
                VBox rentalCard = createRentalCard(rental);
                rentalsContainer.getChildren().add(rentalCard);
            }
        }

        VBox headerBox = new VBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.getChildren().addAll(backBtn, title, emailLabel);

        contentArea.getChildren().addAll(headerBox, rentalsContainer);
    }

    // === RENTAL CARD ===
    private VBox createRentalCard(Rentalinfo rental) {
        VBox card = new VBox(20);
        card.setPadding(new Insets(25));
        card.setMaxWidth(950);
        card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 15;"
        );

        // Car Info
        HBox carInfoBox = new HBox(20);
        carInfoBox.setAlignment(Pos.CENTER_LEFT);

        Label carIcon = new Label("🚗");
        carIcon.setStyle("-fx-font-size: 40px;");

        VBox carDetails = new VBox(8);
        Label carName = new Label(rental.getBrand() + " " + rental.getModel()+"\n");
        carName.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        carName.setStyle("-fx-text-fill: white;");

        Label carId = new Label("Car ID: " + rental.getCarId()+"\nPlate number: "+rental.getPlate_number());
        carId.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 14px;");

        carDetails.getChildren().addAll(carName, carId);
        carInfoBox.getChildren().addAll(carIcon, carDetails);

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

        card.getChildren().addAll(carInfoBox, detailsGrid, statusBox);
        return card;
    }
}