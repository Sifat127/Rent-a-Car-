package model;

public class Car extends Vehicle {

    public Car(String vehicleId, String brand, String model,
               String registrationNumber, double dailyRate) {

        super(vehicleId, brand, model, registrationNumber, dailyRate);
    }

    @Override
    public String getCategory() {
        return "Car";
    }
}