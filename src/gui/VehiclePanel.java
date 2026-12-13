package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.*;
import manager.VehicleManager;
import utility.FileHandler;

public class VehiclePanel extends JPanel {

    private VehicleManager vehicleManager;

    private JTable vehicleTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;

    public VehiclePanel(VehicleManager vehicleManager) {

        this.vehicleManager = vehicleManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Vehicle fleet");
        title.setFont(UITheme.FONT_H1);
        JLabel subtitle = new JLabel("Manage cars, bikes and trucks");
        subtitle.setForeground(UITheme.MUTED);
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(heading, BorderLayout.WEST);

        // Table
        String[] columns = {
            "Vehicle ID", "Category", "Brand", "Model",
            "Registration", "Daily Rate", "Status"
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

        // Top panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        north.add(topPanel, BorderLayout.SOUTH);

        searchField = new JTextField(18);
        UITheme.styleField(searchField);

        JButton searchButton = UITheme.primaryButton("Search");
        JButton showAllButton = UITheme.secondaryButton("Show All");

        topPanel.add(new JLabel("Search Vehicle:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);

        // Bottom panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addButton = UITheme.primaryButton("Add vehicle");
        JButton updateButton = UITheme.secondaryButton("Update vehicle");
        JButton deleteButton = UITheme.secondaryButton("Delete vehicle");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        add(north, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        addButton.addActionListener(e -> addVehicle());
        updateButton.addActionListener(e -> updateVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());

        searchButton.addActionListener(e -> searchVehicle());
        showAllButton.addActionListener(e -> refreshTable());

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
                vehicle.getRegistrationNumber(),
                vehicle.getDailyRate(),
                vehicle.getStatus()
            };

            tableModel.addRow(row);
        }
    }

    private void addVehicle() {

        JTextField idField = new JTextField();
        JTextField brandField = new JTextField();
        JTextField modelField = new JTextField();
        JTextField registrationField = new JTextField();
        JTextField rateField = new JTextField();

        JComboBox<String> categoryBox = new JComboBox<>(
                new String[]{"Car", "Bike", "Van/Truck"}
        );

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Vehicle ID:"));
        panel.add(idField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);

        panel.add(new JLabel("Brand:"));
        panel.add(brandField);

        panel.add(new JLabel("Model:"));
        panel.add(modelField);

        panel.add(new JLabel("Registration Number:"));
        panel.add(registrationField);

        panel.add(new JLabel("Daily Rate (BDT):"));
        panel.add(rateField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Add New Vehicle",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String id = idField.getText().trim();
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            String registration = registrationField.getText().trim();
            double rate = Double.parseDouble(rateField.getText());

            if (id.isEmpty() || brand.isEmpty() ||
                model.isEmpty() || registration.isEmpty() || rate <= 0) {

                JOptionPane.showMessageDialog(
                        this, "Please enter valid information.");
                return;
            }

            Vehicle vehicle;

            String category = (String) categoryBox.getSelectedItem();

            if (category.equals("Car")) {
                vehicle = new Car(id, brand, model, registration, rate);
            } else if (category.equals("Bike")) {
                vehicle = new Bike(id, brand, model, registration, rate);
            } else {
                vehicle = new Truck(id, brand, model, registration, rate);
            }

            if (vehicleManager.addVehicle(vehicle)) {

                FileHandler.saveVehicles(vehicleManager);
                refreshTable();

                JOptionPane.showMessageDialog(
                        this, "Vehicle added successfully!");

            } else {

                JOptionPane.showMessageDialog(
                        this, "Vehicle ID already exists!");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Daily rate must be a valid number.");
        }
    }

    private void updateVehicle() {

        int row = vehicleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a vehicle first.");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();

        Vehicle vehicle = vehicleManager.findVehicle(id);

        JTextField brandField = new JTextField(vehicle.getBrand());
        JTextField modelField = new JTextField(vehicle.getModel());
        JTextField registrationField =
                new JTextField(vehicle.getRegistrationNumber());
        JTextField rateField =
                new JTextField(String.valueOf(vehicle.getDailyRate()));

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Brand:"));
        panel.add(brandField);

        panel.add(new JLabel("Model:"));
        panel.add(modelField);

        panel.add(new JLabel("Registration Number:"));
        panel.add(registrationField);

        panel.add(new JLabel("Daily Rate (BDT):"));
        panel.add(rateField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Vehicle",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            double rate = Double.parseDouble(rateField.getText());

            if (brandField.getText().trim().isEmpty() ||
                modelField.getText().trim().isEmpty() ||
                registrationField.getText().trim().isEmpty() ||
                rate <= 0) {

                JOptionPane.showMessageDialog(
                        this, "Please enter valid information.");
                return;
            }

            boolean updated = vehicleManager.updateVehicle(
                    id,
                    brandField.getText().trim(),
                    modelField.getText().trim(),
                    registrationField.getText().trim(),
                    rate
            );

            if (updated) {

                FileHandler.saveVehicles(vehicleManager);
                refreshTable();

                JOptionPane.showMessageDialog(
                        this, "Vehicle updated successfully!");

            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this, "Daily rate must be a valid number.");
        }
    }

    private void deleteVehicle() {

        int row = vehicleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a vehicle first.");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this vehicle?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            if (vehicleManager.deleteVehicle(id)) {

                FileHandler.saveVehicles(vehicleManager);
                refreshTable();

                JOptionPane.showMessageDialog(
                        this, "Vehicle deleted successfully!");

            } else {

                JOptionPane.showMessageDialog(
                        this, "Cannot delete this vehicle. It may be rented.");
            }
        }
    }

    private void searchVehicle() {

        String keyword = searchField.getText().trim().toLowerCase();

        tableModel.setRowCount(0);

        for (Vehicle vehicle : vehicleManager.getAllVehicles()) {

            if (vehicle.getVehicleId().toLowerCase().contains(keyword) ||
                vehicle.getBrand().toLowerCase().contains(keyword) ||
                vehicle.getModel().toLowerCase().contains(keyword) ||
                vehicle.getCategory().toLowerCase().contains(keyword)) {

                Object[] row = {
                    vehicle.getVehicleId(),
                    vehicle.getCategory(),
                    vehicle.getBrand(),
                    vehicle.getModel(),
                    vehicle.getRegistrationNumber(),
                    vehicle.getDailyRate(),
                    vehicle.getStatus()
                };

                tableModel.addRow(row);
            }
        }
    }
}
