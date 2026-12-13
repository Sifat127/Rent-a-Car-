package model;

import java.time.LocalDate;

public class Car extends Vehicle {

    public Car(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate) {

        super(vehicleId, brand, model, registrationNumber, dailyRate);
    }

    public Car(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate,
               LocalDate fitnessExpiryDate, int totalRentals) {
        super(vehicleId, brand, model, registrationNumber, dailyRate,
                fitnessExpiryDate, totalRentals);
    }

    public Car(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate, String status,
               LocalDate fitnessExpiryDate, int totalRentals) {
        super(vehicleId, brand, model, registrationNumber, dailyRate,
                status, fitnessExpiryDate, totalRentals);
    }

    @Override
    public String getCategory() {
        return "Car";
    }
}