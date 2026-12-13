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
    private boolean withDriver;
    private String addons;
    private String promoCode;
    private double finalTotal;
    private String inspectionNotes;

    public Rental(String rentalId, Customer customer, Vehicle vehicle,
                  LocalDate rentalDate, LocalDate returnDate) {
        this(rentalId, customer, vehicle, rentalDate, returnDate,
                false, "NONE", "NONE", calculateRentalCharge(vehicle,
                        rentalDate, returnDate), "NONE", "ACTIVE");
    }

    public Rental(String rentalId, Customer customer, Vehicle vehicle,
                  LocalDate rentalDate, LocalDate returnDate,
                  boolean withDriver, String addons, String promoCode,
                  double finalTotal, String inspectionNotes) {
        this(rentalId, customer, vehicle, rentalDate, returnDate,
                withDriver, addons, promoCode, finalTotal, inspectionNotes,
                "ACTIVE");
    }

    public Rental(String rentalId, Customer customer, Vehicle vehicle,
                  LocalDate rentalDate, LocalDate returnDate,
                  boolean withDriver, String addons, String promoCode,
                  double finalTotal, String inspectionNotes, String status) {
        this.rentalId = rentalId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.rentalDate = rentalDate;
        this.returnDate = returnDate;

        this.rentalDays = (int) ChronoUnit.DAYS.between(
                rentalDate, returnDate);

        this.rentalCharge = calculateRentalCharge(vehicle, rentalDate, returnDate);
        this.status = status == null || status.trim().isEmpty()
                ? "ACTIVE" : status;
        this.withDriver = withDriver;
        this.addons = defaultIfBlank(addons, "NONE");
        this.promoCode = defaultIfBlank(promoCode, "NONE");
        this.finalTotal = finalTotal;
        this.inspectionNotes = defaultIfBlank(inspectionNotes, "NONE");
    }

    private static double calculateRentalCharge(Vehicle vehicle,
                                                LocalDate rentalDate,
                                                LocalDate returnDate) {
        return vehicle.getDailyRate()
                * ChronoUnit.DAYS.between(rentalDate, returnDate);
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    public String getRentalId() {
        return rentalId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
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

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isWithDriver() {
        return withDriver;
    }

    public void setWithDriver(boolean withDriver) {
        this.withDriver = withDriver;
    }

    public String getAddons() {
        return addons;
    }

    public void setAddons(String addons) {
        this.addons = defaultIfBlank(addons, "NONE");
    }

    public String getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = defaultIfBlank(promoCode, "NONE");
    }

    public double getFinalTotal() {
        return finalTotal;
    }

    public void setFinalTotal(double finalTotal) {
        this.finalTotal = finalTotal;
    }

    public String getInspectionNotes() {
        return inspectionNotes;
    }

    public void setInspectionNotes(String inspectionNotes) {
        this.inspectionNotes = defaultIfBlank(inspectionNotes, "NONE");
    }

    public long calculateOverdueDays(LocalDate actualReturnDate) {
        if (actualReturnDate == null || returnDate == null
                || !actualReturnDate.isAfter(returnDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(returnDate, actualReturnDate);
    }

    public double calculateLateFee(LocalDate actualReturnDate) {
        return calculateOverdueDays(actualReturnDate)
                * (vehicle.getDailyRate() * 1.5);
    }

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
