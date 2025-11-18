package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class AdminEditCar {

    private Stage stage;
    private Admin loggedInAdmin;
    private Databse db;
    private VBox contentArea;

    public AdminEditCar(Stage stage, Admin admin) {
        this.stage = stage;
        this.loggedInAdmin = admin;
        this.db = new Databse();
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        root.setLeft(createSidebar());
        root.setCenter(createEditCarContent());

        return new Scene(root, 1400, 900);
    }

    // ==================== EDIT CAR CONTENT ====================
    private ScrollPane createEditCarContent() {
        contentArea = new VBox(20);
        contentArea.setPadding(new Insets(40));
        contentArea.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("✏️ Edit Car");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        VBox searchBox = createSearchBox();

        contentArea.getChildren().addAll(title, searchBox);

        ScrollPane scroll = new ScrollPane(contentArea);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scroll;
    }

    private VBox createSearchBox() {
        VBox searchBox = new VBox(20);
        searchBox.setMaxWidth(700);
        searchBox.setPadding(new Insets(30));
        searchBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 20;"
        );
        searchBox.setAlignment(Pos.CENTER);

        Label searchLabel = new Label("Search Car");
        searchLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        searchLabel.setStyle("-fx-text-fill: white;");

        ComboBox<String> searchFieldCombo = new ComboBox<>();
        searchFieldCombo.getItems().addAll("ID", "Brand", "Model", "Plate Number");
        searchFieldCombo.setValue("Brand");
        searchFieldCombo.setPrefHeight(45);
        searchFieldCombo.setPrefWidth(650);
        searchFieldCombo.setStyle(
                "-fx-background-color: rgba(255,255,255,0.1);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(255,255,255,0.3);" +
                        "-fx-border-radius: 10;"
        );

        TextField searchField = createStyledTextField("Enter search value...");

        Button searchBtn = new Button("🔍 Search");
        searchBtn.setPrefHeight(50);
        searchBtn.setPrefWidth(650);
        searchBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
        );

        searchBtn.setOnAction(e -> {
            String searchBy = searchFieldCombo.getValue();
            String searchValue = searchField.getText().trim();

            if (searchValue.isEmpty()) {
                showAlert("Error", "Please enter a search value", Alert.AlertType.ERROR);
                return;
            }

            List<Car> results = db.searchCars(searchBy, searchValue);

            if (results.isEmpty()) {
                showAlert("Not Found", "No cars found matching your search", Alert.AlertType.INFORMATION);
            } else {
                displaySearchResults(results);
            }
        });

        searchBox.getChildren().addAll(searchLabel, searchFieldCombo, searchField, searchBtn);
        return searchBox;
    }

    private void displaySearchResults(List<Car> cars) {
        // Remove previous results if any
        if (contentArea.getChildren().size() > 2) {
            contentArea.getChildren().remove(2, contentArea.getChildren().size());
        }

        VBox resultsBox = new VBox(15);
        resultsBox.setMaxWidth(700);
        resultsBox.setPadding(new Insets(30));
        resultsBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 20;"
        );

        Label resultsLabel = new Label("Search Results (" + cars.size() + " found)");
        resultsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        resultsLabel.setStyle("-fx-text-fill: white;");
        resultsBox.getChildren().add(resultsLabel);

        for (Car car : cars) {
            HBox carBox = createCarResultBox(car);
            resultsBox.getChildren().add(carBox);
        }

        contentArea.getChildren().add(resultsBox);
    }

    private HBox createCarResultBox(Car car) {
        HBox carBox = new HBox(15);
        carBox.setPadding(new Insets(15));
        carBox.setAlignment(Pos.CENTER_LEFT);
        carBox.setStyle(
                "-fx-background-color: rgba(139, 92, 246, 0.1);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 10;"
        );

        VBox infoBox = new VBox(5);
        Label carInfo = new Label(car.getBrand() + " " + car.getModel() +" \nOut of Service?"+car.getOutOfService());
        carInfo.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        carInfo.setStyle("-fx-text-fill: white;");

        Label plateInfo = new Label("Plate: " + car.getPlate_number());
        plateInfo.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 14px;");

        Label priceInfo = new Label("$" + car.getPricePerDay() + "/day");
        priceInfo.setStyle("-fx-text-fill: #10B981; -fx-font-size: 14px; -fx-font-weight: bold;");

        infoBox.getChildren().addAll(carInfo, plateInfo, priceInfo);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button editBtn = new Button("✏️ Edit");
        editBtn.setPrefHeight(40);
        editBtn.setPrefWidth(120);
        editBtn.setStyle(
                "-fx-background-color: rgba(59, 130, 246, 0.3);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        editBtn.setOnAction(e -> showEditForm(car));

        carBox.getChildren().addAll(infoBox, spacer, editBtn);
        return carBox;
    }

    private void showEditForm(Car car) {
        // Remove search results and show edit form
        if (contentArea.getChildren().size() > 2) {
            contentArea.getChildren().remove(2, contentArea.getChildren().size());
        }

        VBox editFormBox = new VBox(20);
        editFormBox.setMaxWidth(700);
        editFormBox.setPadding(new Insets(40));
        editFormBox.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 20;"
        );
        editFormBox.setAlignment(Pos.CENTER_LEFT);

        Label formTitle = new Label("Edit: " + car.getBrand() + " " + car.getModel());
        formTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        formTitle.setStyle("-fx-text-fill: white;");

        // Non-editable info
        Label idLabel = new Label("Car ID: " + car.getId());
        idLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 14px;");

        Label brandModelLabel = new Label("Brand & Model: " + car.getBrand() + " " + car.getModel());
        brandModelLabel.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 14px;");

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: rgba(255,255,255,0.2);");

        // Editable fields

        TextField priceField = createStyledTextField("Price Per Day");
        priceField.setText(String.valueOf(car.getPricePerDay()));

        TextField plateField = createStyledTextField("Plate Number");
        plateField.setText(car.getPlate_number());

        TextArea descField = createStyledTextArea("Description");
        descField.setText(car.getDescription());
        descField.setPrefHeight(100);



        ComboBox<String> comboBoxOOS = new ComboBox<>();
        Label outOfServiceLabel = new Label("Out of Service:");
        outOfServiceLabel.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;"
        );
        comboBoxOOS.setPrefHeight(45);
        comboBoxOOS.setPrefWidth(650);
        comboBoxOOS.setStyle(
                "-fx-background-color: rgba(255,255,255,0.1);" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: rgba(255,255,255,0.3);" +
                        "-fx-border-radius: 10;"
        );
        // Add values
        comboBoxOOS.getItems().addAll("false", "true");
        comboBoxOOS.setValue(car.getOutOfService());


        HBox imageBox = new HBox(10);
        imageBox.setAlignment(Pos.CENTER_LEFT);
        TextField imageField = createStyledTextField("Image Path");
        imageField.setText(car.getImage());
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

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);

        Button saveBtn = new Button("💾 Save Changes");
        saveBtn.setPrefHeight(50);
        saveBtn.setPrefWidth(300);
        saveBtn.setStyle(
                "-fx-background-color: linear-gradient(to right, #10B981, #059669);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
        );
        saveBtn.setOnAction(e -> {
            String priceStr = priceField.getText().trim();
            String plate = plateField.getText().trim();
            String desc = descField.getText().trim();
            String imagePath = imageField.getText().trim();
            String newOutOfServiceStatus = comboBoxOOS.getValue();

            if (priceStr.isEmpty() || plate.isEmpty() || desc.isEmpty() || imagePath.isEmpty()) {
                showAlert("Error", "Please fill in all fields", Alert.AlertType.ERROR);
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
                if (price <= 0) {
                    showAlert("Error", "Price must be greater than 0", Alert.AlertType.ERROR);
                    return;
                }
            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid price format", Alert.AlertType.ERROR);
                return;
            }

            // Check if the new plate number already exists (and isn't the same car)
            List<Car> allCars = db.fetchCarsNotOutOfService();
            for (Car existingCar : allCars) {
                if (existingCar.getPlate_number().equalsIgnoreCase(plate)
                        && existingCar.getId() != car.getId()) {
                    showAlert("Error", "This plate number already exists in another car!", Alert.AlertType.ERROR);
                    return;
                }
            }

            // ✅ NEW: Check if car is being marked as out of service
            boolean wasInService = car.getOutOfService().equals("false");
            boolean nowOutOfService = newOutOfServiceStatus.equals("true");

            if (wasInService && nowOutOfService) {
                // Car is being taken out of service - warn admin about future reservations
                int affectedReservations = db.countFutureReservations(car.getId());

                if (affectedReservations > 0) {
                    Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmAlert.setTitle("Confirm Out of Service");
                    confirmAlert.setHeaderText("This car has " + affectedReservations + " future reservation(s)");
                    confirmAlert.setContentText("Marking this car as out of service will automatically cancel all future reservations. Do you want to continue?");

                    if (confirmAlert.showAndWait().get() != ButtonType.OK) {
                        return; // Admin cancelled the action
                    }
                }
            }

            // Update the car
            boolean success = db.updateCar(car.getId(), price, imagePath, desc, plate, newOutOfServiceStatus);

            if (success) {
                // ✅ NEW: If car was marked out of service, delete future rentals
                if (wasInService && nowOutOfService) {
                    int deletedCount = db.deleteFutureRentals(car.getId());
                    showAlert("Success",
                            "Car updated successfully!\n" +
                                    (deletedCount > 0 ? deletedCount + " future reservation(s) cancelled.\nAn email will be sent to all the renters to inform them." : "No future reservations to cancel."),
                            Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Success", "Car updated successfully!", Alert.AlertType.INFORMATION);
                }

                // Refresh the view
                contentArea.getChildren().clear();
                Label title = new Label("✏️ Edit Car");
                title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
                title.setStyle("-fx-text-fill: white;");
                contentArea.getChildren().addAll(title, createSearchBox());
            } else {
                showAlert("Error", "Failed to update car.", Alert.AlertType.ERROR);
            }
        });


        Button cancelBtn = new Button("❌ Cancel");
        cancelBtn.setPrefHeight(50);
        cancelBtn.setPrefWidth(300);
        cancelBtn.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.3);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: #EF4444;" +
                        "-fx-border-radius: 12;" +
                        "-fx-cursor: hand;"
        );
        cancelBtn.setOnAction(e -> {
            // Go back to search
            contentArea.getChildren().clear();
            Label title = new Label("✏️ Edit Car");
            title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
            title.setStyle("-fx-text-fill: white;");
            contentArea.getChildren().addAll(title, createSearchBox());
        });

        buttonBox.getChildren().addAll(saveBtn, cancelBtn);

        editFormBox.getChildren().addAll(
                formTitle, idLabel, brandModelLabel, separator,
                priceField,outOfServiceLabel, comboBoxOOS, plateField, descField, imageBox, buttonBox
        );

        contentArea.getChildren().add(editFormBox);
    }

    // ==================== SIDEBAR ====================
    private VBox createSidebar() {
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(30, 20, 30, 20));
        sidebar.setPrefWidth(280);
        sidebar.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.95);" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-width: 0 1 0 0;"
        );

        // Header
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 20, 0));

        Label title = new Label("Admin Panel");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setStyle("-fx-text-fill: #8B5CF6;");

        Label welcome = new Label("Welcome, " + loggedInAdmin.getFname());
        welcome.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");

        header.getChildren().addAll(title, welcome);

        // Menu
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

        // Logout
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
            case "➕ Add Car":
                stage.setScene(new AdminAddCar(stage, loggedInAdmin).getScene());
                break;
            case "Edit Car":
                // Already on this page, just refresh
                stage.setScene(new AdminEditCar(stage, loggedInAdmin).getScene());
                break;
            case "Edit csv":
                stage.setScene(new ManagecsvStage(stage, loggedInAdmin).getScene());
                break;
            case "See Messages":
                stage.setScene(new MessagesStage(stage, loggedInAdmin).getScene());
                break;
            case "Search Client":
                stage.setScene(new AdminSearchClient(stage, loggedInAdmin).getScene());
                break;
            case "Create Admin":
                stage.setScene(new CreateAdmin(stage,loggedInAdmin).getScene());
            case "Edit Admin":
                stage.setScene(new EditAdmin(stage,loggedInAdmin).getScene());
            case "Search Car":
                stage.setScene(new AdminSearchCar(stage,loggedInAdmin).getScene());
                break;
        }
    }

    // ==================== HELPER METHODS ====================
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