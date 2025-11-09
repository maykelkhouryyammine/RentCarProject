package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class DescriptionPane extends StackPane {

    private Car car;
    private Client client;
    private Databse db;
    private Stage stage;

    // UI Components for date selection
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Label totalPriceLabel;
    private Button confirmButton;
    private VBox dateSelectionBox;
    private VBox confirmationBox;

    // State management
    private boolean datesSelected = false;
    private LocalDate selectedStartDate;
    private LocalDate selectedEndDate;
    private double calculatedTotal;

    public DescriptionPane(Car car, Client client, Databse db, Stage stage) {
        this.car = car;
        this.client = client;
        this.db = db;
        this.stage = stage;

        setupPane();
    }

    private void setupPane() {
        // Background image with blur effect
        ImageView backgroundImage = new ImageView();
        try {
            Image image = new Image(car.getImage());
            backgroundImage.setImage(image);

            // Make it fill the entire stage
            backgroundImage.fitWidthProperty().bind(stage.widthProperty());
            backgroundImage.fitHeightProperty().bind(stage.heightProperty());
            backgroundImage.setPreserveRatio(false);

            // Apply a soft blur to darken and defocus the background
            backgroundImage.setEffect(new GaussianBlur(20));
            backgroundImage.setOpacity(0.7);
        } catch (Exception e) {
            System.err.println("Error loading car image: " + e.getMessage());
        }


        // Semi-transparent overlay
        Pane overlay = new Pane();
        overlay.setStyle("-fx-background-color: rgba(15, 23, 42, 0.85);");

        // Main content container
        VBox mainContent = new VBox(25);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(40));
        mainContent.setMaxWidth(800);
        mainContent.setMaxHeight(650);
        mainContent.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.95);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.5);" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 20;"
        );

        // Close button
        Button closeButton = new Button("✕");
        closeButton.setStyle(
                "-fx-background-color: rgba(239, 68, 68, 0.2);" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 50%;" +
                        "-fx-min-width: 40px;" +
                        "-fx-min-height: 40px;" +
                        "-fx-cursor: hand;"
        );
        closeButton.setOnAction(e -> closePane());

        HBox closeBox = new HBox(closeButton);
        closeBox.setAlignment(Pos.TOP_RIGHT);

        // Car details section
        VBox carDetails = createCarDetailsSection();

        // Date selection section (initially visible)
        dateSelectionBox = createDateSelectionSection();

        // Confirmation section (initially hidden)
        confirmationBox = createConfirmationSection();
        confirmationBox.setVisible(false);
        confirmationBox.setManaged(false);

        mainContent.getChildren().addAll(closeBox, carDetails, dateSelectionBox, confirmationBox);

        this.getChildren().addAll(backgroundImage, overlay, mainContent);
    }

    private VBox createCarDetailsSection() {
        VBox details = new VBox(15);
        details.setAlignment(Pos.CENTER);
        details.setPadding(new Insets(20));
        details.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.6);" +
                        "-fx-background-radius: 15;"
        );

        // Car image (non-blurred)
        ImageView carImage = new ImageView();
        try {
            Image image = new Image(car.getImage(), 400, 250, false, true);
            carImage.setImage(image);
            carImage.setFitWidth(400);
            carImage.setFitHeight(250);
            carImage.setPreserveRatio(true);
            carImage.setSmooth(true);
            carImage.setStyle("-fx-background-radius: 12;");
        } catch (Exception e) {
            Label fallback = new Label("🚗");
            fallback.setFont(Font.font(100));
            fallback.setStyle("-fx-text-fill: white;");
            details.getChildren().add(fallback);
        }

        // Brand and Model
        Label brandModel = new Label(car.getBrand() + " " + car.getModel());
        brandModel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        brandModel.setStyle("-fx-text-fill: white;");

        // Car ID
        Label carId = new Label("Car Plate: " + car.getPlate_number());
        carId.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        carId.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.6);");

        // Description
        Label description = new Label(car.getDescription());
        description.setFont(Font.font("Arial", FontWeight.NORMAL, 15));
        description.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8);");
        description.setWrapText(true);
        description.setMaxWidth(600);
        description.setAlignment(Pos.CENTER);

        // Price
        HBox priceBox = new HBox(10);
        priceBox.setAlignment(Pos.CENTER);
        Label priceLabel = new Label("$" + String.format("%.2f", car.getPricePerDay()));
        priceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        priceLabel.setStyle("-fx-text-fill: #EC4899;");
        Label perDayLabel = new Label("per day");
        perDayLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        perDayLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.7);");
        priceBox.getChildren().addAll(priceLabel, perDayLabel);

        details.getChildren().addAll(carImage, brandModel, carId, description, priceBox);

        ArrayList<String> rentals = db.getCarRentalPeriods(car.getId());
        if (!rentals.isEmpty()) {
            VBox rentalBox = new VBox(8);
            rentalBox.setAlignment(Pos.CENTER_LEFT);
            rentalBox.setPadding(new Insets(15, 0, 0, 0));
            rentalBox.setStyle(
                    "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                            "-fx-background-radius: 10;" +
                            "-fx-padding: 10;"
            );

            Label title = new Label("🚗 Already Rented On:");
            title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            title.setStyle("-fx-text-fill: #FACC15;");

            VBox list = new VBox(5);
            for (String r : rentals) {
                Label date = new Label("• " + r);
                date.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
                date.setStyle("-fx-text-fill: rgba(255,255,255,0.85);");
                list.getChildren().add(date);
            }

            rentalBox.getChildren().addAll(title, list);
            details.getChildren().add(rentalBox);
        } else {
            Label freeLabel = new Label("✅ Currently available — no active bookings!");
            freeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            freeLabel.setStyle("-fx-text-fill: #22C55E;");
            details.getChildren().add(freeLabel);
        }
        return details;
    }

    private VBox createDateSelectionSection() {
        VBox dateBox = new VBox(20);
        dateBox.setAlignment(Pos.CENTER);
        dateBox.setPadding(new Insets(20));
        dateBox.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.6);" +
                        "-fx-background-radius: 15;"
        );

        Label title = new Label("📅 Select Rental Period");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setStyle("-fx-text-fill: white;");

        HBox datesRow = new HBox(30);
        datesRow.setAlignment(Pos.CENTER);

        // Start Date
        VBox startBox = new VBox(10);
        startBox.setAlignment(Pos.CENTER);
        Label startLabel = new Label("Start Date");
        startLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");
        startDatePicker = new DatePicker();
        startDatePicker.setValue(LocalDate.now());
        startDatePicker.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.8);" +
                        "-fx-text-fill: white;"
        );
        startDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });
        startBox.getChildren().addAll(startLabel, startDatePicker);

        // End Date
        VBox endBox = new VBox(10);
        endBox.setAlignment(Pos.CENTER);
        Label endLabel = new Label("End Date");
        endLabel.setStyle("-fx-text-fill: rgba(255, 255, 255, 0.8); -fx-font-size: 14px;");
        endDatePicker = new DatePicker();
        endDatePicker.setValue(LocalDate.now().plusDays(1));
        endDatePicker.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.8);" +
                        "-fx-text-fill: white;"
        );
        endDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate startDate = startDatePicker.getValue();
                setDisable(empty || (startDate != null && date.isBefore(startDate.plusDays(1))));
            }
        });
        endBox.getChildren().addAll(endLabel, endDatePicker);

        datesRow.getChildren().addAll(startBox, endBox);

        // Calculate button
        Button calculateButton = new Button("Calculate Total");
        calculateButton.setPrefWidth(250);
        calculateButton.setPrefHeight(45);
        calculateButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #8B5CF6, #EC4899);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        calculateButton.setOnAction(e -> handleCalculate());

        dateBox.getChildren().addAll(title, datesRow, calculateButton);
        return dateBox;
    }

    private VBox createConfirmationSection() {
        VBox confirmBox = new VBox(20);
        confirmBox.setAlignment(Pos.CENTER);
        confirmBox.setPadding(new Insets(25));
        confirmBox.setStyle(
                "-fx-background-color: rgba(34, 197, 94, 0.15);" +
                        "-fx-background-radius: 15;" +
                        "-fx-border-color: rgba(34, 197, 94, 0.4);" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );

        Label title = new Label("✓ Booking Summary");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        title.setStyle("-fx-text-fill: #22C55E;");

        VBox summaryDetails = new VBox(10);
        summaryDetails.setAlignment(Pos.CENTER);

        Label datesLabel = new Label();
        datesLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 15));
        datesLabel.setStyle("-fx-text-fill: white;");

        totalPriceLabel = new Label();
        totalPriceLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        totalPriceLabel.setStyle("-fx-text-fill: #EC4899;");

        summaryDetails.getChildren().addAll(datesLabel, totalPriceLabel);

        HBox buttonsRow = new HBox(15);
        buttonsRow.setAlignment(Pos.CENTER);

        Button backButton = new Button("← Change Dates");
        backButton.setPrefWidth(180);
        backButton.setPrefHeight(45);
        backButton.setStyle(
                "-fx-background-color: rgba(100, 100, 100, 0.3);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        backButton.setOnAction(e -> showDateSelection());

        confirmButton = new Button("Confirm Booking");
        confirmButton.setPrefWidth(180);
        confirmButton.setPrefHeight(45);
        confirmButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #22C55E, #10B981);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 15px;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        confirmButton.setOnAction(e -> handleConfirmBooking());

        buttonsRow.getChildren().addAll(backButton, confirmButton);

        confirmBox.getChildren().addAll(title, summaryDetails, buttonsRow);

        // Store reference to dates label for updating
        confirmBox.setUserData(datesLabel);

        return confirmBox;
    }

    private void handleCalculate() {
        selectedStartDate = startDatePicker.getValue();
        selectedEndDate = endDatePicker.getValue();

        // ✅ NEW
        if (db.isCarRentedDuring(car.getId(), selectedStartDate, selectedEndDate)) {
            showAlert("Date Conflict",
                    "This car is already rented during your selected period. " +
                            "Please choose different dates.");
            return;
        }



        if (selectedStartDate == null || selectedEndDate == null) {
            showAlert("Invalid Dates", "Please select both start and end dates.");
            return;
        }

        if (selectedEndDate.isBefore(selectedStartDate.plusDays(1))) {
            showAlert("Invalid Dates", "End date must be at least one day after start date.");
            return;
        }

        long days = ChronoUnit.DAYS.between(selectedStartDate, selectedEndDate);
        calculatedTotal = days * car.getPricePerDay();

        // Update confirmation box
        Label datesLabel = (Label) confirmationBox.getUserData();
        datesLabel.setText(String.format("📅 %s to %s (%d days)",
                selectedStartDate, selectedEndDate, days));
        totalPriceLabel.setText(String.format("Total: $%.2f", calculatedTotal));

        // Show confirmation, hide date selection
        dateSelectionBox.setVisible(false);
        dateSelectionBox.setManaged(false);
        confirmationBox.setVisible(true);
        confirmationBox.setManaged(true);

        datesSelected = true;
    }

    private void showDateSelection() {
        confirmationBox.setVisible(false);
        confirmationBox.setManaged(false);
        dateSelectionBox.setVisible(true);
        dateSelectionBox.setManaged(true);
        datesSelected = false;
    }

    private void handleConfirmBooking() {
        if (!datesSelected) {
            showAlert("Error", "Please calculate the total first.");
            return;
        }

        // Insert rental into database
        boolean success = db.insertRent(
                car.getId(),
                client.getEmail(),
                selectedStartDate.toString(),
                selectedEndDate.toString(),
                calculatedTotal
        );

        if (success) {
            // Update car availability
            boolean updated = db.updateCarAvailabilityToFalse(car.getId());

            if (updated) {
                showSuccessAlert();
                // Refresh the rent page
                RentACarStage rentStage = new RentACarStage(stage, client);
                stage.setScene(rentStage.getScene());
            } else {
                showAlert("Error", "Failed to update car availability.");
            }
        } else {
            showAlert("Error", "Failed to create rental. Please try again.");
        }
    }

    private void closePane() {
        // Return to rent page
        RentACarStage rentStage = new RentACarStage(stage, client);
        stage.setScene(rentStage.getScene());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccessAlert() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Booking Confirmed");
        alert.setHeaderText("🎉 Rental Successful!");
        alert.setContentText(String.format(
                "You have successfully rented the %s %s!\n\n" +
                        "Rental Period: %s to %s\n" +
                        "Total Cost: $%.2f\n\n" +
                        "Enjoy your ride!",
                car.getBrand(), car.getModel(),
                selectedStartDate, selectedEndDate,
                calculatedTotal
        ));
        alert.showAndWait();
    }
}