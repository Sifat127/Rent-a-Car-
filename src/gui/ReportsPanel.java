package gui;

import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;

import model.*;
import manager.*;

public class ReportsPanel extends JPanel {

    private VehicleManager vehicleManager;
    private CustomerManager customerManager;
    private RentalManager rentalManager;

    private JLabel totalVehiclesLabel;
    private JLabel availableVehiclesLabel;
    private JLabel rentedVehiclesLabel;
    private JLabel totalCustomersLabel;
    private JLabel activeRentalsLabel;
    private JLabel completedRentalsLabel;
    private JLabel totalRevenueLabel;

    public ReportsPanel(
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager) {

        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Business overview");
        title.setFont(UITheme.FONT_H1);
        JLabel subtitle = new JLabel("Live metrics from the current rental workspace");
        subtitle.setForeground(UITheme.MUTED);
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);

        JPanel reportPanel = new JPanel(new GridLayout(2, 4, 16, 16));
        reportPanel.setOpaque(false);

        totalVehiclesLabel = new JLabel();
        availableVehiclesLabel = new JLabel();
        rentedVehiclesLabel = new JLabel();
        totalCustomersLabel = new JLabel();
        activeRentalsLabel = new JLabel();
        completedRentalsLabel = new JLabel();
        totalRevenueLabel = new JLabel();

        reportPanel.add(createCard("Total Vehicles", totalVehiclesLabel));
        reportPanel.add(createCard("Available Vehicles", availableVehiclesLabel));
        reportPanel.add(createCard("Rented Vehicles", rentedVehiclesLabel));
        reportPanel.add(createCard("Total Customers", totalCustomersLabel));
        reportPanel.add(createCard("Active Rentals", activeRentalsLabel));
        reportPanel.add(createCard("Completed Rentals", completedRentalsLabel));
        reportPanel.add(createCard("Total Revenue", totalRevenueLabel));

        JButton refreshButton = UITheme.secondaryButton("Refresh reports");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(heading, BorderLayout.NORTH);
        add(reportPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshReports());

        refreshReports();
    }

    private JPanel createCard(String title, JLabel valueLabel) {
        JPanel card = UITheme.cardLayout();
        card.setLayout(new BorderLayout(8, 8));
        JLabel titleLabel = new JLabel(title.toUpperCase());
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(UITheme.TEXT);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshReports() {

        int totalVehicles = vehicleManager.getAllVehicles().size();

        int available = 0;
        int rented = 0;

        for (Vehicle vehicle : vehicleManager.getAllVehicles()) {

            if (vehicle.getStatus().equals("Available")) {
                available++;
            } else if (vehicle.getStatus().equals("Rented")) {
                rented++;
            }
        }

        int totalCustomers = customerManager.getAllCustomers().size();

        int active = rentalManager.getActiveRentals().size();
        int completed = rentalManager.getCompletedRentals().size();

        double revenue = 0;

        for (Rental rental : rentalManager.getCompletedRentals()) {
            revenue += rental.getRentalCharge();
        }

        DecimalFormat df = new DecimalFormat("#,##0.00");

        totalVehiclesLabel.setText(String.valueOf(totalVehicles));
        availableVehiclesLabel.setText(String.valueOf(available));
        rentedVehiclesLabel.setText(String.valueOf(rented));
        totalCustomersLabel.setText(String.valueOf(totalCustomers));
        activeRentalsLabel.setText(String.valueOf(active));
        completedRentalsLabel.setText(String.valueOf(completed));
        totalRevenueLabel.setText("৳ " + df.format(revenue));
    }
}