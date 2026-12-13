package model;

import java.time.LocalDate;

public abstract class Vehicle {

    private String vehicleId;
    private String brand;
    private String model;
    private String registrationNumber;
    private double dailyRate;
    private String status;
    private LocalDate fitnessExpiryDate;
    private int totalRentals;

    public Vehicle(String vehicleId, String brand, String model,
                   String registrationNumber, double dailyRate) {
        this(vehicleId, brand, model, registrationNumber, dailyRate,
                "Available", null, 0);
    }

    public Vehicle(String vehicleId, String brand, String model,
                   String registrationNumber, double dailyRate,
                   LocalDate fitnessExpiryDate, int totalRentals) {
        this(vehicleId, brand, model, registrationNumber, dailyRate,
                "Available", fitnessExpiryDate, totalRentals);
    }

    public Vehicle(String vehicleId, String brand, String model,
                   String registrationNumber, double dailyRate, String status,
                   LocalDate fitnessExpiryDate, int totalRentals) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.dailyRate = dailyRate;
        this.status = status == null || status.trim().isEmpty()
                ? "Available" : status;
        this.fitnessExpiryDate = fitnessExpiryDate;
        this.totalRentals = Math.max(0, totalRentals);
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getFitnessExpiryDate() {
        return fitnessExpiryDate;
    }

    public int getTotalRentals() {
        return totalRentals;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setFitnessExpiryDate(LocalDate fitnessExpiryDate) {
        this.fitnessExpiryDate = fitnessExpiryDate;
    }

    public void setTotalRentals(int totalRentals) {
        this.totalRentals = Math.max(0, totalRentals);
    }

    public void incrementTotalRentals() {
        if (totalRentals < Integer.MAX_VALUE) {
            totalRentals++;
        }
    }

    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(status);
    }

    public boolean isUnderMaintenance() {
        return "Maintenance".equalsIgnoreCase(status);
    }

    public boolean isFitnessExpiringSoon() {
        return fitnessExpiryDate != null
                && !fitnessExpiryDate.isAfter(LocalDate.now().plusDays(7));
    }

    public boolean isServiceDue() {
        return totalRentals > 0 && totalRentals % 10 == 0;
    }

    public abstract String getCategory();

    public void displayDetails() {

        System.out.println("Vehicle ID: " + vehicleId);
        System.out.println("Brand: " + brand);
        System.out.println("Model: " + model);
        System.out.println("Registration: " + registrationNumber);
        System.out.println("Category: " + getCategory());
        System.out.println("Daily Rate: " + dailyRate);
        System.out.println("Status: " + status);
    }
}