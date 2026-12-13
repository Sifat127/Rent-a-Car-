package model;

public class Truck extends Vehicle {

    public Truck(String vehicleId, String brand, String model,
                    String registrationNumber, double dailyRate) {

        super(vehicleId, brand, model, registrationNumber, dailyRate);
    }

    @Override
    public String getCategory() {
        return "Truck";
    }
}