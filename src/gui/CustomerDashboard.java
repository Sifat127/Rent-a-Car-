package gui;

import javax.swing.*;
import java.awt.*;

import model.*;
import manager.*;

public class CustomerDashboard extends JFrame {

    private Customer customer;
    private Admin admin;

    private VehicleManager vehicleManager;
    private CustomerManager customerManager;
    private RentalManager rentalManager;

    public CustomerDashboard(
            Customer customer,
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager,
            Admin admin) {

        this.customer = customer;
        this.admin = admin;
        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;

        setTitle("RentWheels - Customer workspace");
        setSize(1180, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.NAVY);
        sidebar.setPreferredSize(new Dimension(220, 760));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        JLabel brand = new JLabel("RentWheels");
        brand.setForeground(Color.WHITE);
        brand.setFont(UITheme.FONT_H2);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(34));

        CardLayout cards = new CardLayout();
        JPanel content = new JPanel(cards);
        content.add(new AvailableVehiclesPanel(customer, vehicleManager, rentalManager), "Vehicles");
        content.add(new CustomerRentalsPanel(customer, rentalManager), "Rentals");
        content.add(new CustomerProfilePanel(customer, customerManager), "Profile");

        String[] names = {"Vehicles", "Rentals", "Profile"};
        for (String name : names) {
            JButton item = new JButton(name.equals("Vehicles") ? "Available Vehicles" : name.equals("Rentals") ? "My Rentals" : "My Profile");
            item.setMaximumSize(new Dimension(188, 44));
            item.setAlignmentX(Component.CENTER_ALIGNMENT);
            item.setFont(UITheme.FONT_BUTTON);
            item.setForeground(new Color(203, 213, 225));
            item.setBackground(UITheme.NAVY);
            item.setBorder(new javax.swing.border.EmptyBorder(10, 16, 10, 16));
            item.setHorizontalAlignment(SwingConstants.LEFT);
            item.setFocusPainted(false);
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            item.addActionListener(e -> cards.show(content, name));
            sidebar.add(item);
            sidebar.add(Box.createVerticalStrut(6));
        }
        sidebar.add(Box.createVerticalGlue());
        JLabel user = new JLabel("<html><b>" + customer.getFullName() + "</b><br><font color='#94A3B8'>Customer</font></html>");
        user.setForeground(Color.WHITE);
        sidebar.add(user);
        JButton logout = UITheme.secondaryButton("Sign out");
        logout.setAlignmentX(Component.CENTER_ALIGNMENT);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame(customerManager, vehicleManager, rentalManager, admin);
        });
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(logout);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setVisible(true);
    }
}
