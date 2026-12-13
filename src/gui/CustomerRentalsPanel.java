package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Customer;
import model.Rental;
import manager.RentalManager;

public class CustomerRentalsPanel extends JPanel {

    private Customer customer;
    private RentalManager rentalManager;

    private JTable rentalTable;
    private DefaultTableModel tableModel;

    private JComboBox<String> filterBox;

    public CustomerRentalsPanel(
            Customer customer,
            RentalManager rentalManager) {

        this.customer = customer;
        this.rentalManager = rentalManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Table columns
        String[] columns = {
            "Rental ID",
            "Vehicle",
            "Rental Date",
            "Return Date",
            "Days",
            "Total Charge (BDT)",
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

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        filterButton.addActionListener(e -> applyFilter());
        refreshButton.addActionListener(e -> refreshTable());

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Rental rental : rentalManager.getAllRentals()) {

            if (rental.getCustomer().getUserId()
                    .equals(customer.getUserId())) {

                addRentalRow(rental);
            }
        }
    }

    private void applyFilter() {

        tableModel.setRowCount(0);

        String filter = (String) filterBox.getSelectedItem();

        for (Rental rental : rentalManager.getAllRentals()) {

            boolean belongsToCustomer =
                    rental.getCustomer().getUserId()
                    .equals(customer.getUserId());

            boolean matchesFilter =
                    filter.equals("All Rentals") ||
                    rental.getStatus().equals(filter.toUpperCase());

            if (belongsToCustomer && matchesFilter) {
                addRentalRow(rental);
            }
        }
    }

    private void addRentalRow(Rental rental) {

        Object[] row = {
            rental.getRentalId(),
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
}