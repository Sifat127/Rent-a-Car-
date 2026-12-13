package model;

public class Bike extends Vehicle {

    public Bike(String vehicleId, String brand, String model,
                String registrationNumber, double dailyRate) {

        super(vehicleId, brand, model, registrationNumber, dailyRate);
    }

    @Override
    public String getCategory() {
        return "Bike";
    }
}