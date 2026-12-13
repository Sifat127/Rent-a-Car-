package model;

import java.time.LocalDate;

public class Van extends Vehicle {

    public Van(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate) {
        super(vehicleId, brand, model, registrationNumber, dailyRate);
    }

    public Van(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate,
               LocalDate fitnessExpiryDate, int totalRentals) {
        super(vehicleId, brand, model, registrationNumber, dailyRate,
                fitnessExpiryDate, totalRentals);
    }

    public Van(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate, String status,
               LocalDate fitnessExpiryDate, int totalRentals) {
        super(vehicleId, brand, model, registrationNumber, dailyRate,
                status, fitnessExpiryDate, totalRentals);
    }

    @Override
    public String getCategory() {
        return "Van";
    }
}
