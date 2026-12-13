package gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import model.*;
import manager.*;

public class CustomerDashboard extends JFrame {

    private Customer customer;
    private Admin admin;

    private VehicleManager vehicleManager;
    private CustomerManager customerManager;
    private RentalManager rentalManager;
    private PromoManager promoManager;

    public CustomerDashboard(
            Customer customer,
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager,
            Admin admin) {
        this(customer, vehicleManager, customerManager, rentalManager, admin,
                new PromoManager());
    }

    public CustomerDashboard(
            Customer customer,
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager,
            Admin admin,
            PromoManager promoManager) {

        UITheme.init();
        this.customer = customer;
        this.admin = admin;
        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;
        this.promoManager = promoManager == null
                ? new PromoManager() : promoManager;

        setTitle("Rent a Car - Customer workspace");
        setSize(1180, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BACKGROUND);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.NAVY);
        sidebar.setPreferredSize(new Dimension(220, 760));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("RENT A CAR");
        brand.setForeground(UITheme.CYAN);
        brand.setFont(UITheme.FONT_H2);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        JLabel workspaceLabel = new JLabel("CLIENT PORTAL");
        workspaceLabel.setForeground(UITheme.MUTED);
        workspaceLabel.setFont(UITheme.FONT_SMALL);
        workspaceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(workspaceLabel);
        sidebar.add(Box.createVerticalStrut(34));

        CyberCardHost content = new CyberCardHost();
        content.add(new AvailableVehiclesPanel(customer, vehicleManager,
                rentalManager, this.promoManager), "Vehicles");
        content.add(new CustomerRentalsPanel(customer, rentalManager), "Rentals");
        content.add(new CustomerProfilePanel(customer, customerManager), "Profile");

        String[] names = {"Vehicles", "Rentals", "Profile"};
        ArrayList<CyberSidebarButton> navButtons = new ArrayList<>();
        for (String name : names) {
            String label = name.equals("Vehicles") ? "Available Vehicles"
                    : name.equals("Rentals") ? "My Rentals" : "My Profile";
            CyberSidebarButton navItem = new CyberSidebarButton(label);
            navItem.setActive(name.equals("Vehicles"));
            navButtons.add(navItem);
            navItem.addActionListener(e -> {
                content.showCard(name);
                for (CyberSidebarButton button : navButtons) {
                    button.setActive(button == navItem);
                }
            });
            navItem.setMaximumSize(new Dimension(188, 46));
            navItem.setAlignmentX(Component.CENTER_ALIGNMENT);
            sidebar.add(navItem);
            sidebar.add(Box.createVerticalStrut(6));
        }
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(UITheme.identityPanel(customer.getFullName(), "CUSTOMER"));
        JButton logout = UITheme.dangerButton("Sign out");
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(customerManager, vehicleManager, rentalManager,
                    admin, this.promoManager);
        });
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(logout);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setVisible(true);
    }
}
