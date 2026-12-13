package model;

public abstract class Vehicle {

    private String vehicleId;
    private String brand;
    private String model;
    private String registrationNumber;
    private double dailyRate;
    private String status;

    public Vehicle(String vehicleId, String brand, String model,
                   String registrationNumber, double dailyRate) {

        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.dailyRate = dailyRate;
        this.status = "Available";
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