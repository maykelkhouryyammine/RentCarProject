package com.example.carentalapp;

public class Car {
    private int id;
    private String brand;
    private String model;
    private double pricePerDay;
    private boolean available;
    private String image; // ✅ new field for image path
    private String description;

    private String plate_number;
    private String outOfService;
    // Empty constructor
    public Car() {}

    // Constructor
    public Car(int id, String brand, String model, double pricePerDay, boolean available,
               String image,String description,String plate_number,String outOfService) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.pricePerDay = pricePerDay;
        this.available = available;
        this.image = image;
        this.description=description;
        this.plate_number=plate_number;
        this.outOfService=outOfService;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getPlate_number() {
        return plate_number;
    }

    public void setPlate_number(String plate_number) {
        this.plate_number = plate_number;
    }

    public String getOutOfService(){return outOfService;}

    public void setOutOfService(String outOfService){this.outOfService=outOfService;}

}
