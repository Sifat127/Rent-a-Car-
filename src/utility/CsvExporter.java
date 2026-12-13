package utility;

import model.Customer;
import model.Rental;
import model.Vehicle;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CsvExporter {

    private static final String[] RENTAL_HEADERS = {
        "Rental ID", "Customer ID", "Customer Name", "Vehicle ID", "Vehicle",
        "Start Date", "End Date", "Days", "With Driver", "Add-ons",
        "Promo Code", "Final Total (BDT)", "Status", "Inspection Notes"
    };

    private CsvExporter() {
    }

    public static void exportRentals(List<Rental> rentals, Path targetFile)
            throws IOException {
        List<List<String>> rows = new ArrayList<>();
        rows.add(Arrays.asList(RENTAL_HEADERS));
        if (rentals != null) {
            for (Rental rental : rentals) {
                rows.add(Arrays.asList(
                        rental.getRentalId(),
                        rental.getCustomer().getUserId(),
                        rental.getCustomer().getFullName(),
                        rental.getVehicle().getVehicleId(),
                        rental.getVehicle().getBrand() + " "
                                + rental.getVehicle().getModel(),
                        rental.getRentalDate().toString(),
                        rental.getReturnDate().toString(),
                        Integer.toString(rental.getRentalDays()),
                        Boolean.toString(rental.isWithDriver()),
                        rental.getAddons(),
                        rental.getPromoCode(),
                        money(rental.getFinalTotal()),
                        rental.getStatus(),
                        rental.getInspectionNotes()));
            }
        }
        writeRows(targetFile, rows);
    }

    public static void exportReportSummary(List<Vehicle> vehicles,
                                           List<Customer> customers,
                                           List<Rental> rentals,
                                           Path targetFile) throws IOException {
        List<Vehicle> vehicleList = vehicles == null
                ? new ArrayList<>() : vehicles;
        List<Customer> customerList = customers == null
                ? new ArrayList<>() : customers;
        List<Rental> rentalList = rentals == null
                ? new ArrayList<>() : rentals;

        int available = 0;
        int rented = 0;
        int maintenance = 0;
        for (Vehicle vehicle : vehicleList) {
            if (vehicle.isAvailable()) {
                available++;
            } else if ("Rented".equalsIgnoreCase(vehicle.getStatus())) {
                rented++;
            } else if (vehicle.isUnderMaintenance()) {
                maintenance++;
            }
        }

        int activeRentals = 0;
        int completedRentals = 0;
        double completedRevenue = 0d;
        Map<String, Integer> bookingsByCategory = new LinkedHashMap<>();
        bookingsByCategory.put("Car", 0);
        bookingsByCategory.put("Bike", 0);
        bookingsByCategory.put("Truck", 0);
        bookingsByCategory.put("Van", 0);

        for (Rental rental : rentalList) {
            if ("ACTIVE".equalsIgnoreCase(rental.getStatus())) {
                activeRentals++;
            } else if ("COMPLETED".equalsIgnoreCase(rental.getStatus())) {
                completedRentals++;
                completedRevenue += rental.getFinalTotal();
            }

            String category = rental.getVehicle().getCategory();
            String knownCategory = findCategoryKey(bookingsByCategory, category);
            if (knownCategory == null) {
                bookingsByCategory.put(category, 1);
            } else {
                bookingsByCategory.put(knownCategory,
                        bookingsByCategory.get(knownCategory) + 1);
            }
        }

        List<List<String>> rows = new ArrayList<>();
        rows.add(Arrays.asList("Section", "Metric", "Value"));
        rows.add(Arrays.asList("Fleet", "Total Vehicles",
                Integer.toString(vehicleList.size())));
        rows.add(Arrays.asList("Fleet", "Available Vehicles",
                Integer.toString(available)));
        rows.add(Arrays.asList("Fleet", "Rented Vehicles",
                Integer.toString(rented)));
        rows.add(Arrays.asList("Fleet", "Maintenance Vehicles",
                Integer.toString(maintenance)));
        rows.add(Arrays.asList("Customers", "Total Customers",
                Integer.toString(customerList.size())));
        rows.add(Arrays.asList("Customers", "Blacklisted Customers",
                Integer.toString(countBlacklisted(customerList))));
        rows.add(Arrays.asList("Rentals", "Active Rentals",
                Integer.toString(activeRentals)));
        rows.add(Arrays.asList("Rentals", "Completed Rentals",
                Integer.toString(completedRentals)));
        rows.add(Arrays.asList("Revenue", "Completed Revenue (BDT)",
                money(completedRevenue)));
        for (Map.Entry<String, Integer> entry : bookingsByCategory.entrySet()) {
            rows.add(Arrays.asList("Category Bookings", entry.getKey(),
                    Integer.toString(entry.getValue())));
        }
        writeRows(targetFile, rows);
    }

    public static Path showExportDialog(Component parent,
                                        String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export CSV");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "CSV files (*.csv)", "csv"));
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setSelectedFile(new File(withCsvExtension(defaultFileName)));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        Path selectedPath = chooser.getSelectedFile().toPath();
        if (!selectedPath.getFileName().toString()
                .toLowerCase(Locale.ROOT).endsWith(".csv")) {
            selectedPath = selectedPath.resolveSibling(
                    selectedPath.getFileName().toString() + ".csv");
        }

        if (Files.exists(selectedPath)) {
            int overwrite = JOptionPane.showConfirmDialog(parent,
                    "The selected file already exists. Replace it?",
                    "Confirm Export", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (overwrite != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return selectedPath;
    }

    private static void writeRows(Path targetFile, List<List<String>> rows)
            throws IOException {
        if (targetFile == null) {
            throw new IllegalArgumentException("targetFile cannot be null");
        }

        Path absoluteTarget = targetFile.toAbsolutePath();
        Path parent = absoluteTarget.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temporaryFile = absoluteTarget.resolveSibling(
                absoluteTarget.getFileName().toString() + ".tmp");

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile,
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE)) {
                writer.write('\uFEFF');
                for (List<String> row : rows) {
                    for (int column = 0; column < row.size(); column++) {
                        if (column > 0) {
                            writer.write(',');
                        }
                        writer.write(escapeCsv(row.get(column)));
                    }
                    writer.write("\r\n");
                }
            }
            Files.move(temporaryFile, absoluteTarget,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static int countBlacklisted(List<Customer> customers) {
        int count = 0;
        for (Customer customer : customers) {
            if (customer.isBlacklisted()) {
                count++;
            }
        }
        return count;
    }

    private static String findCategoryKey(Map<String, Integer> categories,
                                           String category) {
        for (String knownCategory : categories.keySet()) {
            if (knownCategory.equalsIgnoreCase(category)) {
                return knownCategory;
            }
        }
        return null;
    }

    private static String withCsvExtension(String fileName) {
        String name = fileName == null || fileName.trim().isEmpty()
                ? "export.csv" : fileName.trim();
        return name.toLowerCase(Locale.ROOT).endsWith(".csv")
                ? name : name + ".csv";
    }

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }

    private static String escapeCsv(String value) {
        String field = value == null ? "" : value;
        if (field.indexOf(',') >= 0 || field.indexOf('"') >= 0
                || field.indexOf('\r') >= 0 || field.indexOf('\n') >= 0) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}
