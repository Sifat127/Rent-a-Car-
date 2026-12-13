package manager;

import model.Vehicle;
import java.util.ArrayList;

public class VehicleManager {

    private ArrayList<Vehicle> vehicles;

    public VehicleManager() {
        vehicles = new ArrayList<>();
    }

    public boolean addVehicle(Vehicle vehicle) {

        if (findVehicle(vehicle.getVehicleId()) != null) {
            return false;
        }

        vehicles.add(vehicle);
        return true;
    }

    public Vehicle findVehicle(String vehicleId) {

        for (Vehicle vehicle : vehicles) {

            if (vehicle.getVehicleId().equalsIgnoreCase(vehicleId)) {
                return vehicle;
            }
        }

        return null;
    }

    public boolean deleteVehicle(String vehicleId) {

        Vehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null || vehicle.getStatus().equals("Rented")) {
            return false;
        }

        vehicles.remove(vehicle);
        return true;
    }

    public boolean updateVehicle(String vehicleId, String brand,
                                 String model, String registrationNumber,
                                 double dailyRate) {

        Vehicle vehicle = findVehicle(vehicleId);

        if (vehicle == null || dailyRate <= 0) {
            return false;
        }

        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setDailyRate(dailyRate);

        return true;
    }

    public boolean replaceVehicle(String vehicleId, Vehicle replacement) {
        if (vehicleId == null || replacement == null
                || replacement.getVehicleId() == null
                || !vehicleId.equalsIgnoreCase(replacement.getVehicleId())) {
            return false;
        }

        for (int index = 0; index < vehicles.size(); index++) {
            if (vehicles.get(index).getVehicleId()
                    .equalsIgnoreCase(vehicleId)) {
                vehicles.set(index, replacement);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles);
    }

}