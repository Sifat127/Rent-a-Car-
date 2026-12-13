package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

import model.*;
import manager.*;
import utility.FileHandler;

public class AvailableVehiclesPanel extends JPanel {

    private Customer customer;
    private VehicleManager vehicleManager;
    private RentalManager rentalManager;

    private JTable vehicleTable;
    private DefaultTableModel tableModel;

    public AvailableVehiclesPanel(
            Customer customer,
            VehicleManager vehicleManager,
            RentalManager rentalManager) {

        this.customer = customer;
        this.vehicleManager = vehicleManager;
        this.rentalManager = rentalManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] columns = {
            "Vehicle ID",
            "Category",
            "Brand",
            "Model",
            "Daily Rate (BDT)",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new JTable(tableModel);
        UITheme.styleTable(vehicleTable);

        JScrollPane scrollPane = new JScrollPane(vehicleTable);

        JButton bookButton = new JButton("Book Selected Vehicle");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(bookButton);
        buttonPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        bookButton.addActionListener(e -> bookVehicle());
        refreshButton.addActionListener(e -> refreshTable());

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Vehicle vehicle : vehicleManager.getAllVehicles()) {

            Object[] row = {
                vehicle.getVehicleId(),
                vehicle.getCategory(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getDailyRate(),
                vehicle.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    private void bookVehicle() {

        int row = vehicleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a vehicle first.");
            return;
        }

        String vehicleId = tableModel.getValueAt(row, 0).toString();

        Vehicle vehicle = vehicleManager.findVehicle(vehicleId);

        if (!vehicle.getStatus().equals("Available")) {

            JOptionPane.showMessageDialog(
                    this, "This vehicle is currently unavailable.");
            return;
        }

        String daysInput = JOptionPane.showInputDialog(
                this,
                "Enter rental duration (days):"
        );

        if (daysInput == null) {
            return;
        }

        try {

            int days = Integer.parseInt(daysInput.trim());

            if (days <= 0) {
                JOptionPane.showMessageDialog(
                        this, "Rental duration must be at least 1 day.");
                return;
            }

            LocalDate rentalDate = LocalDate.now();
            LocalDate returnDate = rentalDate.plusDays(days);

            double totalCharge = vehicle.getDailyRate() * days;

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Vehicle: " + vehicle.getBrand() + " "
                            + vehicle.getModel()
                    + "\nRental Date: " + rentalDate
                    + "\nReturn Date: " + returnDate
                    + "\nDuration: " + days + " days"
                    + "\nTotal Charge: ৳" + totalCharge
                    + "\n\nConfirm Booking?",
                    "Booking Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            String rentalId = String.format(
                    "R%03d",
                    rentalManager.getAllRentals().size() + 1
            );
            int sequence = rentalManager.getAllRentals().size() + 1;
            do {
                rentalId = String.format("R%03d", sequence++);
            } while (rentalManager.findRental(rentalId) != null);

            Rental rental = rentalManager.bookVehicle(
                    rentalId,
                    customer,
                    vehicle,
                    rentalDate,
                    returnDate
            );

            if (rental != null) {

                FileHandler.saveRentals(rentalManager);
                FileHandler.saveVehicles(vehicleManager);
                FileHandler.generateBill(rental);

                refreshTable();

                JOptionPane.showMessageDialog(
                        this,
                        "Booking successful!\nRental ID: " + rentalId
                );

            } else {

                JOptionPane.showMessageDialog(
                        this, "Booking failed. Please try again.");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Please enter a valid number of days.");
        }
    }
}