package com.example.carentalapp;
import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        // Create and show login page immediately
        CarRentalLogin login = new CarRentalLogin(stage);

        stage.setScene(login.getScene());
        stage.setTitle("Luxury Car Rental - Login");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
