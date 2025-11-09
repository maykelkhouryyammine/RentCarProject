package com.example.carentalapp;

import java.time.LocalDate;

public class Rentalinfo {
    private int carId;
    private String brand;
    private String model;
    private String carImage;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalAmount;
    private double pricePerDay;
    private String plate_number;

    public Rentalinfo(int carId, String brand, String model, String carImage,
                      LocalDate startDate, LocalDate endDate, double totalAmount, double pricePerDay,String plate_number) {
        this.carId = carId;
        this.brand = brand;
        this.model = model;
        this.carImage = carImage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalAmount = totalAmount;
        this.pricePerDay = pricePerDay;
        this.plate_number=plate_number;
    }

    // ✅ Getters
    public int getCarId() { return carId; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public String getCarImage() { return carImage; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public double getTotalAmount() { return totalAmount; }
    public double getPricePerDay() { return pricePerDay; }
    public String getPlate_number(){return this.plate_number;}

    // ✅ Optional: convenience method for duration
    public long getDurationDays() {
        return java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
}
