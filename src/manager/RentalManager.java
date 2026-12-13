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

        if (!vehicle.getStatus().equals("Available")) {
            return null;
        }

        if (returnDate == null || rentalDate == null ||
            !returnDate.isAfter(rentalDate)) {
            return null;
        }

        Rental rental = new Rental(
                rentalId, customer, vehicle, rentalDate, returnDate);

        vehicle.setStatus("Rented");
        rentals.add(rental);

        return rental;
    }

    public Rental findRental(String rentalId) {

        for (Rental rental : rentals) {

            if (rental.getRentalId().equalsIgnoreCase(rentalId)) {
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