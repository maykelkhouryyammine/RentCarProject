package com.example.carentalapp;

import java.util.ArrayList;

public class Client extends Person {
    private ArrayList<Car> cars;

    // Empty constructor
    public Client() {
        cars = new ArrayList<>();
    }

    // Constructor
    public Client(String email, String fname, String lname, String password) {
        super(email, fname, lname, password);
        cars = new ArrayList<>();
    }

    // Getters and Setters for the cars list
    public ArrayList<Car> getCars() {
        return cars;
    }

    public void setCars(ArrayList<Car> cars) {
        this.cars = cars;
    }

    // Optional: method to add a car
    public void addCar(Car car) {
        cars.add(car);
    }

    // Optional: method to remove a car
    public void removeCar(Car car) {
        cars.remove(car);
    }
}
