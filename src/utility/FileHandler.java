package utility;

import model.*;
import manager.VehicleManager;
import manager.CustomerManager;
import manager.RentalManager;
import java.time.LocalDate;

import java.io.*;
import java.nio.file.*;

public class FileHandler {

    private static final String VEHICLE_FILE = "data/vehicles.txt";
    private static final String CUSTOMER_FILE = "data/customers.txt";
    private static final String RENTAL_FILE = "data/rentals.txt";
    private static final String BILL_FOLDER = "data/bills/";

    public static void saveVehicles(VehicleManager manager) {

        try {
            Files.createDirectories(Paths.get("data"));

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(VEHICLE_FILE));

            for (Vehicle vehicle : manager.getAllVehicles()) {

                writer.write(
                        vehicle.getVehicleId() + "|" +
                        vehicle.getCategory() + "|" +
                        vehicle.getBrand() + "|" +
                        vehicle.getModel() + "|" +
                        vehicle.getRegistrationNumber() + "|" +
                        vehicle.getDailyRate() + "|" +
                        vehicle.getStatus()
                );

                writer.newLine();
            }

            writer.close();

            System.out.println("Vehicles saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving vehicles: " + e.getMessage());
        }
    }

    public static void loadVehicles(VehicleManager manager) {

        File file = new File(VEHICLE_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                if (data.length != 7) {
                    continue;
                }

                String id = data[0];
                String category = data[1];
                String brand = data[2];
                String model = data[3];
                String registration = data[4];
                double rate = Double.parseDouble(data[5]);

                Vehicle vehicle = null;

                switch (category) {
                    case "Car":
                        vehicle = new Car(id, brand, model, registration, rate);
                        break;

                    case "Bike":
                        vehicle = new Bike(id, brand, model, registration, rate);
                        break;

                    case "Truck":
                        vehicle = new Truck(id, brand, model, registration, rate);
                        break;
                }

                if (vehicle != null) {
                vehicle.setStatus("Available");
                manager.addVehicle(vehicle);
                }
            }

            System.out.println("Vehicles loaded successfully.");

        } catch (IOException | RuntimeException e) {
            System.out.println("Error loading vehicles: " + e.getMessage());
        }
    }


    public static void saveCustomers(CustomerManager manager) {

        try {
            Files.createDirectories(Paths.get("data"));

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(CUSTOMER_FILE));

            for (Customer customer : manager.getAllCustomers()) {

                writer.write(
                        customer.getUserId() + "|" +
                        customer.getFullName() + "|" +
                        customer.getUsername() + "|" +
                        customer.getPassword() + "|" +
                        customer.getPhone()
                );

                writer.newLine();
            }

            writer.close();

            System.out.println("Customers saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    public static void loadCustomers(CustomerManager manager) {

        File file = new File(CUSTOMER_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                if (data.length != 5) {
                    continue;
                }

                Customer customer = new Customer(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4]
                );

                manager.registerCustomer(customer);
            }

            System.out.println("Customers loaded successfully.");

        } catch (IOException | RuntimeException e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }



    public static void saveRentals(RentalManager manager) {

        try {
            Files.createDirectories(Paths.get("data"));

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(RENTAL_FILE));

            for (Rental rental : manager.getAllRentals()) {

                writer.write(
                        rental.getRentalId() + "|" +
                        rental.getCustomer().getUserId() + "|" +
                        rental.getVehicle().getVehicleId() + "|" +
                        rental.getRentalDate() + "|" +
                        rental.getReturnDate() + "|" +
                        rental.getStatus()
                );

                writer.newLine();
            }

            writer.close();

            System.out.println("Rentals saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving rentals: " + e.getMessage());
        }
    }


    public static void loadRentals(RentalManager rentalManager,
                                CustomerManager customerManager,
                                VehicleManager vehicleManager) {

        File file = new File(RENTAL_FILE);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split("\\|");

                if (data.length != 6) {
                    continue;
                }

                String rentalId = data[0];
                String customerId = data[1];
                String vehicleId = data[2];

                Customer customer = customerManager.findCustomer(customerId);
                Vehicle vehicle = vehicleManager.findVehicle(vehicleId);

                if (customer == null || vehicle == null) {
                    continue;
                }

                LocalDate rentalDate = LocalDate.parse(data[3]);
                LocalDate returnDate = LocalDate.parse(data[4]);

                Rental rental = rentalManager.bookVehicle(
                        rentalId, customer, vehicle,
                        rentalDate, returnDate);

                if (rental != null && data[5].equals("COMPLETED")) {
                    rentalManager.processReturn(rentalId);
                }
            }

            System.out.println("Rentals loaded successfully.");

        } catch (IOException | RuntimeException e) {
            System.out.println("Error loading rentals: " + e.getMessage());
        }
    }


    public static void generateBill(Rental rental) {

        try {
            Files.createDirectories(Paths.get(BILL_FOLDER));

            String fileName = BILL_FOLDER
                    + rental.getRentalId() + "_bill.txt";

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(fileName));

            writer.write("========== RENTWHEELS BILL ==========");
            writer.newLine();

            writer.write("Rental ID: " + rental.getRentalId());
            writer.newLine();

            writer.write("Customer: " + rental.getCustomer().getFullName());
            writer.newLine();

            writer.write("Vehicle: " + rental.getVehicle().getBrand()
                    + " " + rental.getVehicle().getModel());
            writer.newLine();

            writer.write("Category: " + rental.getVehicle().getCategory());
            writer.newLine();

            writer.write("Rental Date: " + rental.getRentalDate());
            writer.newLine();

            writer.write("Return Date: " + rental.getReturnDate());
            writer.newLine();

            writer.write("Rental Days: " + rental.getRentalDays());
            writer.newLine();

            writer.write("Daily Rate: BDT "
                    + rental.getVehicle().getDailyRate());
            writer.newLine();

            writer.write("------------------------------------");
            writer.newLine();

            writer.write("Total Charge: BDT " + rental.getRentalCharge());
            writer.newLine();

            writer.write("====================================");

            writer.close();

            System.out.println("Bill generated successfully.");

        } catch (IOException e) {
            System.out.println("Error generating bill: " + e.getMessage());
        }
    }
}
