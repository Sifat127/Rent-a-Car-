package model;

import java.time.LocalDate;

public class Truck extends Vehicle {

    public Truck(String vehicleId, String brand, String model,
                    String registrationNumber, double dailyRate) {

        super(vehicleId, brand, model, registrationNumber, dailyRate);
    }

    public Truck(String vehicleId, String brand, String model,
                 String registrationNumber, double dailyRate,
                 LocalDate fitnessExpiryDate, int totalRentals) {
        super(vehicleId, brand, model, registrationNumber, dailyRate,
                fitnessExpiryDate, totalRentals);
    }

    public Truck(String vehicleId, String brand, String model,
                 String registrationNumber, double dailyRate, String status,
                 LocalDate fitnessExpiryDate, int totalRentals) {
        super(vehicleId, brand, model, registrationNumber, dailyRate,
                status, fitnessExpiryDate, totalRentals);
    }

    @Override
    public String getCategory() {
        return "Truck";
    }
}