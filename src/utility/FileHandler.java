package utility;

import model.Bike;
import model.Car;
import model.Customer;
import model.PromoCode;
import model.Rental;
import model.Truck;
import model.Van;
import model.Vehicle;
import manager.CustomerManager;
import manager.PromoManager;
import manager.RentalManager;
import manager.VehicleManager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FileHandler {

    private static final Path VEHICLE_FILE = Paths.get("data", "vehicles.txt");
    private static final Path CUSTOMER_FILE = Paths.get("data", "customers.txt");
    private static final Path RENTAL_FILE = Paths.get("data", "rentals.txt");
    private static final Path PROMO_FILE = Paths.get("data", "promos.txt");
    private static final Path BILL_FOLDER = Paths.get("data", "bills");

    public static String sanitize(String input) {
        return input == null ? "" : input.replace('|', ' ')
                .replace('\r', ' ').replace('\n', ' ');
    }

    public static void saveVehicles(VehicleManager manager) {
        saveVehiclesWithResult(manager);
    }

    public static boolean saveVehiclesWithResult(VehicleManager manager) {
        List<String> lines = new ArrayList<>();
        for (Vehicle vehicle : manager.getAllVehicles()) {
            lines.add(String.join("|",
                    sanitize(vehicle.getVehicleId()),
                    sanitize(vehicle.getCategory()),
                    sanitize(vehicle.getBrand()),
                    sanitize(vehicle.getModel()),
                    sanitize(vehicle.getRegistrationNumber()),
                    Double.toString(vehicle.getDailyRate()),
                    sanitize(vehicle.getStatus()),
                    vehicle.getFitnessExpiryDate() == null
                            ? "" : vehicle.getFitnessExpiryDate().toString(),
                    Integer.toString(vehicle.getTotalRentals())));
        }
        return saveLines(VEHICLE_FILE, lines, "vehicles");
    }

    public static void loadVehicles(VehicleManager manager) {
        if (!Files.exists(VEHICLE_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                VEHICLE_FILE, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 6) {
                    warn("Skipping vehicle row " + lineNumber
                            + ": expected at least 6 columns.");
                    continue;
                }

                try {
                    double dailyRate = Double.parseDouble(parts[5]);
                    String status = parts.length > 6 && !parts[6].trim().isEmpty()
                            ? parts[6] : "Available";
                    LocalDate fitnessExpiryDate = parseDateOrDefault(
                            parts.length > 7 ? parts[7] : "", null,
                            "vehicle row " + lineNumber + " fitness expiry");
                    int totalRentals = parseIntOrDefault(
                            parts.length > 8 ? parts[8] : "", 0,
                            "vehicle row " + lineNumber + " rental count");

                    Vehicle vehicle = createVehicle(
                            parts[0], parts[1], parts[2], parts[3], parts[4],
                            dailyRate, status, fitnessExpiryDate, totalRentals);
                    if (vehicle == null) {
                        warn("Skipping vehicle row " + lineNumber
                                + ": unsupported category.");
                    } else if (!manager.addVehicle(vehicle)) {
                        warn("Skipping duplicate vehicle row " + lineNumber + ".");
                    }
                } catch (NumberFormatException e) {
                    warn("Skipping vehicle row " + lineNumber
                            + ": invalid daily rate.");
                }
            }
            System.out.println("Vehicles loaded successfully.");
        } catch (IOException e) {
            System.err.println("Error loading vehicles: " + e.getMessage());
        }
    }

    private static Vehicle createVehicle(String id, String category,
                                         String brand, String model,
                                         String registration, double dailyRate,
                                         String status,
                                         LocalDate fitnessExpiryDate,
                                         int totalRentals) {
        if ("Car".equalsIgnoreCase(category)) {
            return new Car(id, brand, model, registration, dailyRate, status,
                    fitnessExpiryDate, totalRentals);
        }
        if ("Bike".equalsIgnoreCase(category)) {
            return new Bike(id, brand, model, registration, dailyRate, status,
                    fitnessExpiryDate, totalRentals);
        }
        if ("Truck".equalsIgnoreCase(category)) {
            return new Truck(id, brand, model, registration, dailyRate, status,
                    fitnessExpiryDate, totalRentals);
        }
        if ("Van".equalsIgnoreCase(category)) {
            return new Van(id, brand, model, registration, dailyRate, status,
                    fitnessExpiryDate, totalRentals);
        }
        return null;
    }

    public static void saveCustomers(CustomerManager manager) {
        saveCustomersWithResult(manager);
    }

    public static boolean saveCustomersWithResult(CustomerManager manager) {
        List<String> lines = new ArrayList<>();
        for (Customer customer : manager.getAllCustomers()) {
            lines.add(String.join("|",
                    sanitize(customer.getUserId()),
                    sanitize(customer.getFullName()),
                    sanitize(customer.getUsername()),
                    sanitize(customer.getPassword()),
                    sanitize(customer.getPhone()),
                    Integer.toString(customer.getLoyaltyPoints()),
                    Boolean.toString(customer.isBlacklisted())));
        }
        return saveLines(CUSTOMER_FILE, lines, "customers");
    }

    public static void loadCustomers(CustomerManager manager) {
        if (!Files.exists(CUSTOMER_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                CUSTOMER_FILE, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) {
                    warn("Skipping customer row " + lineNumber
                            + ": expected at least 5 columns.");
                    continue;
                }

                int loyaltyPoints = parseIntOrDefault(
                        parts.length > 5 ? parts[5] : "", 0,
                        "customer row " + lineNumber + " loyalty points");
                boolean blacklisted = parts.length > 6
                        && Boolean.parseBoolean(parts[6]);
                Customer customer = new Customer(parts[0], parts[1],
                        parts[2], parts[3], parts[4], loyaltyPoints,
                        blacklisted);
                if (!manager.registerCustomer(customer)) {
                    warn("Skipping duplicate customer row " + lineNumber + ".");
                }
            }
            System.out.println("Customers loaded successfully.");
        } catch (IOException e) {
            System.err.println("Error loading customers: " + e.getMessage());
        }
    }

    public static void saveRentals(RentalManager manager) {
        saveRentalsWithResult(manager);
    }

    public static boolean saveRentalsWithResult(RentalManager manager) {
        List<String> lines = new ArrayList<>();
        for (Rental rental : manager.getAllRentals()) {
            lines.add(String.join("|",
                    sanitize(rental.getRentalId()),
                    sanitize(rental.getCustomer().getUserId()),
                    sanitize(rental.getVehicle().getVehicleId()),
                    rental.getRentalDate().toString(),
                    rental.getReturnDate().toString(),
                    sanitize(rental.getStatus()),
                    Boolean.toString(rental.isWithDriver()),
                    sanitize(rental.getAddons()),
                    sanitize(rental.getPromoCode()),
                    Double.toString(rental.getFinalTotal()),
                    sanitize(rental.getInspectionNotes())));
        }
        return saveLines(RENTAL_FILE, lines, "rentals");
    }

    public static void loadRentals(RentalManager rentalManager,
                                   CustomerManager customerManager,
                                   VehicleManager vehicleManager) {
        if (!Files.exists(RENTAL_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                RENTAL_FILE, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) {
                    warn("Skipping rental row " + lineNumber
                            + ": expected at least 5 columns.");
                    continue;
                }

                try {
                    Customer customer = customerManager.findCustomer(parts[1]);
                    Vehicle vehicle = vehicleManager.findVehicle(parts[2]);
                    if (customer == null || vehicle == null) {
                        warn("Skipping rental row " + lineNumber
                                + ": customer or vehicle was not found.");
                        continue;
                    }

                    LocalDate rentalDate = LocalDate.parse(parts[3]);
                    LocalDate returnDate = LocalDate.parse(parts[4]);
                    boolean withDriver = parts.length > 6
                            && Boolean.parseBoolean(parts[6]);
                    String addons = parts.length > 7 ? parts[7] : "NONE";
                    String promoCode = parts.length > 8 ? parts[8] : "NONE";
                    String inspectionNotes = parts.length > 10
                            ? parts[10] : "NONE";
                    String status = parts.length > 5
                            ? defaultIfBlank(parts[5], "ACTIVE") : "ACTIVE";

                    Rental baseRental = new Rental(parts[0], customer, vehicle,
                            rentalDate, returnDate);
                    double finalTotal = parseDoubleOrDefault(
                            parts.length > 9 ? parts[9] : "",
                            baseRental.getRentalCharge(),
                            "rental row " + lineNumber + " final total");
                    Rental rental = new Rental(parts[0], customer, vehicle,
                            rentalDate, returnDate, withDriver, addons,
                            promoCode, finalTotal, inspectionNotes, status);
                    if (!rentalManager.addLoadedRental(rental)) {
                        warn("Skipping duplicate rental row " + lineNumber + ".");
                    }
                } catch (DateTimeParseException | NumberFormatException e) {
                    warn("Skipping rental row " + lineNumber
                            + ": invalid date or numeric value.");
                }
            }
            System.out.println("Rentals loaded successfully.");
        } catch (IOException e) {
            System.err.println("Error loading rentals: " + e.getMessage());
        }
    }

    public static void loadPromos(PromoManager promoManager) {
        if (!Files.exists(PROMO_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                PROMO_FILE, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 1 || parts[0].trim().isEmpty()) {
                    warn("Skipping promo row " + lineNumber
                            + ": missing code.");
                    continue;
                }

                int discountPercent = parseIntOrDefault(
                        parts.length > 1 ? parts[1] : "", 0,
                        "promo row " + lineNumber + " discount");
                LocalDate expiryDate = parseDateOrDefault(
                        parts.length > 2 ? parts[2] : "", null,
                        "promo row " + lineNumber + " expiry");
                boolean active = parts.length > 3
                        && Boolean.parseBoolean(parts[3]);
                PromoCode promo = new PromoCode(parts[0], discountPercent,
                        expiryDate, active);
                if (!promoManager.addPromo(promo)) {
                    warn("Skipping duplicate promo row " + lineNumber + ".");
                }
            }
            System.out.println("Promos loaded successfully.");
        } catch (IOException e) {
            System.err.println("Error loading promos: " + e.getMessage());
        }
    }

    public static void savePromos(List<PromoCode> promos) {
        savePromosWithResult(promos);
    }

    public static boolean savePromosWithResult(List<PromoCode> promos) {
        List<String> lines = new ArrayList<>();
        for (PromoCode promo : promos) {
            lines.add(String.join("|",
                    sanitize(promo.getCode()),
                    Integer.toString(promo.getDiscountPercent()),
                    promo.getExpiryDate() == null
                            ? "" : promo.getExpiryDate().toString(),
                    Boolean.toString(promo.isActive())));
        }
        return saveLines(PROMO_FILE, lines, "promos");
    }

    public static void reconcileVehicleStatuses(VehicleManager vehicleManager,
                                                RentalManager rentalManager) {
        Set<String> activelyRentedVehicleIds = new HashSet<>();
        for (Rental rental : rentalManager.getActiveRentals()) {
            if (rental.getVehicle() != null
                    && rental.getVehicle().getVehicleId() != null) {
                activelyRentedVehicleIds.add(
                        rental.getVehicle().getVehicleId()
                                .toLowerCase(Locale.ROOT));
            }
        }

        for (Vehicle vehicle : vehicleManager.getAllVehicles()) {
            if (vehicle.isUnderMaintenance()) {
                continue;
            }
            String vehicleId = vehicle.getVehicleId();
            boolean activelyRented = vehicleId != null
                    && activelyRentedVehicleIds.contains(
                            vehicleId.toLowerCase(Locale.ROOT));
            vehicle.setStatus(activelyRented ? "Rented" : "Available");
        }
    }

    public static void generateBill(Rental rental) {
        try {
            Files.createDirectories(BILL_FOLDER);
            Path billFile = BILL_FOLDER.resolve(
                    sanitize(rental.getRentalId()) + "_bill.txt");
            List<String> lines = new ArrayList<>();
            lines.add("========== RENT A CAR BILL ==========");
            lines.add("Rental ID: " + sanitize(rental.getRentalId()));
            lines.add("Customer: " + sanitize(rental.getCustomer().getFullName()));
            lines.add("Vehicle: " + sanitize(rental.getVehicle().getBrand())
                    + " " + sanitize(rental.getVehicle().getModel()));
            lines.add("Category: " + sanitize(rental.getVehicle().getCategory()));
            lines.add("Rental Date: " + rental.getRentalDate());
            lines.add("Return Date: " + rental.getReturnDate());
            lines.add("Rental Days: " + rental.getRentalDays());
            lines.add("Daily Rate: BDT " + rental.getVehicle().getDailyRate());
            lines.add("------------------------------------");
            lines.add("Total Charge: BDT " + rental.getRentalCharge());
            lines.add("====================================");
            writeAtomically(billFile, lines);
            System.out.println("Bill generated successfully.");
        } catch (IOException e) {
            System.err.println("Error generating bill: " + e.getMessage());
        }
    }

    private static boolean saveLines(Path target, List<String> lines,
                                     String description) {
        try {
            writeAtomically(target, lines);
            System.out.println(description + " saved successfully.");
            return true;
        } catch (IOException e) {
            System.err.println("Error saving " + description + ": "
                    + e.getMessage());
            return false;
        }
    }

    private static void writeAtomically(Path target, Iterable<String> lines)
            throws IOException {
        Path parent = target.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temporaryFile = target.resolveSibling(
                target.getFileName().toString() + ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile,
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE)) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            Files.move(temporaryFile, target,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static LocalDate parseDateOrDefault(String value,
                                                LocalDate defaultValue,
                                                String description) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            warn("Invalid " + description + "; using the default value.");
            return defaultValue;
        }
    }

    private static int parseIntOrDefault(String value, int defaultValue,
                                         String description) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            warn("Invalid " + description + "; using the default value.");
            return defaultValue;
        }
    }

    private static double parseDoubleOrDefault(String value,
                                               double defaultValue,
                                               String description) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            warn("Invalid " + description + "; using the default value.");
            return defaultValue;
        }
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.trim().isEmpty() ? defaultValue : value;
    }

    private static void warn(String message) {
        System.err.println(message);
    }
}
