package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rental {

    private String rentalId;
    private Customer customer;
    private Vehicle vehicle;

    private LocalDate rentalDate;
    private LocalDate returnDate;

    private int rentalDays;
    private double rentalCharge;
    private String status;

    // Constructor
    public Rental(String rentalId, Customer customer, Vehicle vehicle,
                  LocalDate rentalDate, LocalDate returnDate) {

        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.rentalDate = rentalDate;
        this.returnDate = returnDate;

        this.rentalDays = (int) ChronoUnit.DAYS.between(
                rentalDate, returnDate);

        this.rentalCharge = vehicle.getDailyRate() * rentalDays;

        this.status = "ACTIVE";
    }

    // Getters
    public String getRentalId() {
        return rentalId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDate getRentalDate() {
        return rentalDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public int getRentalDays() {
        return rentalDays;
    }

    public double getRentalCharge() {
        return rentalCharge;
    }

    public String getStatus() {
        return status;
    }

    // Process return
    public void processReturn() {

        this.status = "COMPLETED";
        vehicle.setStatus("Available");
    }

    // Display rental information
    public void displayDetails() {

        System.out.println("Rental ID: " + rentalId);
        System.out.println("Customer: " + customer.getFullName());
        System.out.println("Vehicle: " + vehicle.getBrand()
                + " " + vehicle.getModel());

        System.out.println("Rental Date: " + rentalDate);
        System.out.println("Return Date: " + returnDate);
        System.out.println("Rental Days: " + rentalDays);

        System.out.println("Rental Charge: " + rentalCharge);
        System.out.println("Status: " + status);
    }
}
