package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Rental;
import manager.RentalManager;
import manager.VehicleManager;
import utility.FileHandler;

public class RentalPanel extends JPanel {

    private RentalManager rentalManager;
    private VehicleManager vehicleManager;

    private JTable rentalTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> filterBox;

    public RentalPanel(RentalManager rentalManager, manager.VehicleManager vehicleManager) {

        this.rentalManager = rentalManager;
        this.vehicleManager = vehicleManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Table columns
        String[] columns = {
            "Rental ID",
            "Customer",
            "Vehicle",
            "Rental Date",
            "Return Date",
            "Days",
            "Charge (BDT)",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        rentalTable = new JTable(tableModel);
        UITheme.styleTable(rentalTable);

        JScrollPane scrollPane = new JScrollPane(rentalTable);

        // Filter panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        filterBox = new JComboBox<>(
                new String[]{"All Rentals", "Active", "Completed"}
        );

        JButton filterButton = new JButton("Apply Filter");
        JButton refreshButton = new JButton("Refresh");

        topPanel.add(new JLabel("Show:"));
        topPanel.add(filterBox);
        topPanel.add(filterButton);
        topPanel.add(refreshButton);

        // Bottom panel
        JPanel bottomPanel = new JPanel(new FlowLayout());

        JButton returnButton = new JButton("Process Return");

        bottomPanel.add(returnButton);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Button actions
        filterButton.addActionListener(e -> applyFilter());
        refreshButton.addActionListener(e -> refreshTable());
        returnButton.addActionListener(e -> processReturn());

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Rental rental : rentalManager.getAllRentals()) {
            addRentalRow(rental);
        }
    }

    private void applyFilter() {

        tableModel.setRowCount(0);

        String filter = (String) filterBox.getSelectedItem();

        for (Rental rental : rentalManager.getAllRentals()) {

            if (filter.equals("All Rentals") ||
                rental.getStatus().equals(filter.toUpperCase())) {

                addRentalRow(rental);
            }
        }
    }

    private void addRentalRow(Rental rental) {

        Object[] row = {
            rental.getRentalId(),
            rental.getCustomer().getFullName(),
            rental.getVehicle().getBrand() + " "
                    + rental.getVehicle().getModel(),
            rental.getRentalDate(),
            rental.getReturnDate(),
            rental.getRentalDays(),
            rental.getRentalCharge(),
            rental.getStatus()
        };

        tableModel.addRow(row);
    }

    private void processReturn() {

        int row = rentalTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a rental first."
            );

            return;
        }

        String rentalId = tableModel.getValueAt(row, 0).toString();

        Rental rental = rentalManager.findRental(rentalId);

        if (rental.getStatus().equals("COMPLETED")) {

            JOptionPane.showMessageDialog(
                    this,
                    "This rental has already been completed."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Confirm that the vehicle has been returned?",
                "Process Return",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (rentalManager.processReturn(rentalId)) {

                FileHandler.saveRentals(rentalManager);
                FileHandler.saveVehicles(vehicleManager);

                FileHandler.generateBill(rental);

                applyFilter();

                JOptionPane.showMessageDialog(
                        this,
                        "Vehicle returned successfully!\n"
                        + "Bill generated successfully."
                );
            }
        }
    }
}