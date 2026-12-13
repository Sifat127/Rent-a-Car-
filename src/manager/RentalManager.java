package manager;

import model.Customer;
import model.Vehicle;
import model.Rental;

import java.util.ArrayList;
import java.time.LocalDate;

public class RentalManager {

    private ArrayList<Rental> rentals;

    public RentalManager() {
        rentals = new ArrayList<>();
    }

    public Rental bookVehicle(String rentalId, Customer customer,
                              Vehicle vehicle, LocalDate rentalDate,
                              LocalDate returnDate) {

        if (vehicle == null || customer == null) {
            return null;
        }
        if (rentalId == null || rentalId.trim().isEmpty()
                || findRental(rentalId) != null) {
            return null;
        }

        if (!vehicle.isAvailable()) {
            return null;
        }

        if (returnDate == null || rentalDate == null ||
            !returnDate.isAfter(rentalDate)) {
            return null;
        }

        Rental rental = new Rental(
                rentalId, customer, vehicle, rentalDate, returnDate);

        vehicle.setStatus("Rented");
        vehicle.incrementTotalRentals();
        rentals.add(rental);

        return rental;
    }

    public boolean addLoadedRental(Rental rental) {
        if (rental == null || rental.getRentalId() == null
                || rental.getRentalId().trim().isEmpty()
                || findRental(rental.getRentalId()) != null) {
            return false;
        }
        rentals.add(rental);
        return true;
    }

    public void replaceVehicleReferences(String vehicleId,
                                         Vehicle replacement) {
        if (vehicleId == null || replacement == null) {
            return;
        }
        for (Rental rental : rentals) {
            if (rental.getVehicle() != null
                    && rental.getVehicle().getVehicleId() != null
                    && rental.getVehicle().getVehicleId()
                            .equalsIgnoreCase(vehicleId)) {
                rental.setVehicle(replacement);
            }
        }
    }

    public boolean hasDateConflict(String vehicleId, LocalDate start,
                                   LocalDate end) {
        if (vehicleId == null || start == null || end == null
                || !end.isAfter(start)) {
            return false;
        }

        for (Rental rental : rentals) {
            if (rental == null || rental.getVehicle() == null
                    || rental.getVehicle().getVehicleId() == null
                    || rental.getRentalDate() == null
                    || rental.getReturnDate() == null
                    || !"ACTIVE".equalsIgnoreCase(rental.getStatus())) {
                continue;
            }

            if (vehicleId.equalsIgnoreCase(
                    rental.getVehicle().getVehicleId())
                    && start.isBefore(rental.getReturnDate())
                    && end.isAfter(rental.getRentalDate())) {
                return true;
            }
        }
        return false;
    }

    public Rental findRental(String rentalId) {
        if (rentalId == null) {
            return null;
        }

        for (Rental rental : rentals) {

            if (rental.getRentalId() != null
                    && rental.getRentalId().equalsIgnoreCase(rentalId)) {
                return rental;
            }
        }

        return null;
    }

    public boolean processReturn(String rentalId) {

        Rental rental = findRental(rentalId);

        if (rental == null || rental.getStatus().equals("COMPLETED")) {
            return false;
        }

        rental.processReturn();

        return true;
    }

    public ArrayList<Rental> getAllRentals() {
        return new ArrayList<>(rentals);
    }

    public ArrayList<Rental> getActiveRentals() {

        ArrayList<Rental> activeRentals = new ArrayList<>();

        for (Rental rental : rentals) {

            if (rental.getStatus().equals("ACTIVE")) {
                activeRentals.add(rental);
            }
        }

        return activeRentals;
    }

    public ArrayList<Rental> getCompletedRentals() {

        ArrayList<Rental> completedRentals = new ArrayList<>();

        for (Rental rental : rentals) {

            if (rental.getStatus().equals("COMPLETED")) {
                completedRentals.add(rental);
            }
        }

        return completedRentals;
    }

}