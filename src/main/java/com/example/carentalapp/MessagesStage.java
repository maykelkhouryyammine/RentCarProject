package com.example.carentalapp;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.ArrayList;

public class MessagesStage {
    private Stage stage;
    private Admin loggedInAdmin;
    private Databse database = new Databse();
    private VBox messagesContainer;
    private ComboBox<String> filterBox;

    public MessagesStage(Stage stage, Admin admin) {
        this.stage = stage;
        this.loggedInAdmin = admin;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #0F172A, #1E293B);");

        root.setLeft(createSidebar());
        root.setCenter(createMessagesContent());

        return new Scene(root, 1400, 900);
    }

    // ==================== MESSAGES CONTENT ====================
    private ScrollPane createMessagesContent() {
        VBox content = new VBox(30);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.TOP_CENTER);

        // Title
        Label title = new Label("💬 Client Messages");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        title.setStyle("-fx-text-fill: white;");

        // Filter Controls
        HBox filterBar = createFilterBar();

        // Messages Container
        messagesContainer = new VBox(15);
        messagesContainer.setMaxWidth(900);
        messagesContainer.setPadding(new Insets(40));
        messagesContainer.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.6);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: rgba(139, 92, 246, 0.3);" +
                        "-fx-border-radius: 20;"
        );

        content.getChildren().addAll(title, filterBar, messagesContainer);

        // Load initial messages
        loadMessages();

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scroll;
    }

    private HBox createFilterBar() {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER);

        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("Unread", "Read");
        filterBox.setValue("Unread");
        filterBox.setStyle(
                "-fx-background-color: rgba(139, 92, 246, 0.1);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-background-radius: 8;"
        );
        filterBox.setOnAction(e -> loadMessages());


        bar.getChildren().addAll(filterBox);
        return bar;
    }

    private void loadMessages() {
        messagesContainer.getChildren().clear();

        String filter = filterBox.getValue().equals("Unread") ? "false" : "true";
        ArrayList<Message> messages = database.getMessagesFilteredByString(filter);

        if (messages.isEmpty()) {
            Label noMsg = new Label("📭 No messages found");
            noMsg.setStyle("-fx-font-size: 18px; -fx-text-fill: rgba(255, 255, 255, 0.6); -fx-padding: 40;");
            messagesContainer.getChildren().add(noMsg);
        } else {
            for (Message msg : messages) {
                messagesContainer.getChildren().add(createMessageCard(msg));
            }
        }
    }

    private VBox createMessageCard(Message msg) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setMaxWidth(820);
        card.setStyle(
                "-fx-background-color: rgba(15, 23, 42, 0.8);" +
                        "-fx-border-color: rgba(139, 92, 246, 0.4);" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(139, 92, 246, 0.3), 10, 0, 0, 2);"
        );

        // Header: Email + Date
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label email = new Label("📧 " + msg.getEmail());
        email.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #8B5CF6;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label date = new Label(msg.getDate());
        date.setStyle("-fx-font-size: 12px; -fx-text-fill: rgba(255, 255, 255, 0.5);");

        header.getChildren().addAll(email, spacer, date);

        // Separator
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: rgba(139, 92, 246, 0.3);");

        // Message Text
        Label message = new Label(msg.getMessage());
        message.setWrapText(true);
        message.setStyle(
                "-fx-font-size: 14px; -fx-text-fill: rgba(255, 255, 255, 0.9);" +
                        "-fx-padding: 10 0 0 0; -fx-line-spacing: 2px;"
        );

        card.getChildren().addAll(header, sep, message);

        // Mark as Read button (only for unread messages)
        if (msg.getRed().equals("false")) {
            Button markRead = getButton(msg);
            card.getChildren().add(markRead);
        }

        return card;
    }

    private Button getButton(Message msg) {
        Button markRead = new Button("✅ Mark as Read");
        markRead.setStyle(
                "-fx-background-color: linear-gradient(to right, #22C55E, #16A34A);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 16;" +
                        "-fx-cursor: hand;"
        );
        markRead.setOnAction(e -> {
            database.markMessageAsRead(msg.getId());
            loadMessages();
        });
        return markRead;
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
            case "Edit csv":
                stage.setScene(new ManagecsvStage(stage, loggedInAdmin).getScene());
                break;
            case "See Messages":
                loadMessages(); // Just refresh
                break;

            case "Edit car":
                AdminEditCar adminEditCar=new AdminEditCar(stage,loggedInAdmin);
                stage.setScene(adminEditCar.getScene());
                break;

            case "Search Client":
                AdminSearchClient ad=new AdminSearchClient(stage,loggedInAdmin);
                stage.setScene(ad.getScene());
                break;

            case "Create Admin":
                CreateAdmin ca=new CreateAdmin(stage,loggedInAdmin);
                stage.setScene(ca.getScene());
                break;

            case "Edit Admin":
                EditAdmin ea=new EditAdmin(stage,loggedInAdmin);
                stage.setScene(ea.getScene());
                break;

            case "Search Car":
                stage.setScene(new AdminSearchCar(stage,loggedInAdmin).getScene());
                break;
        }
    }
}