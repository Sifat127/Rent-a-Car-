package gui;

import javax.swing.*;
import java.awt.*;

import model.Admin;
import manager.*;

public class AdminDashboard extends JFrame {

    private Admin admin;

    private VehicleManager vehicleManager;
    private CustomerManager customerManager;
    private RentalManager rentalManager;

    public AdminDashboard(
            Admin admin,
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager) {

        this.admin = admin;
        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;

        setTitle("RentWheels - Admin workspace");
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
        content.setBackground(UITheme.BACKGROUND);
        ReportsPanel reports = new ReportsPanel(vehicleManager, customerManager, rentalManager);
        content.add(reports, "Overview");
        content.add(new VehiclePanel(vehicleManager), "Vehicles");
        content.add(new CustomerPanel(customerManager, rentalManager), "Customers");
        content.add(new RentalPanel(rentalManager, vehicleManager), "Rentals");

        String[] names = {"Overview", "Vehicles", "Customers", "Rentals"};
        for (String name : names) {
            JButton item = new JButton(name);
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
        JLabel user = new JLabel("<html><b>" + admin.getFullName() + "</b><br><font color='#94A3B8'>Administrator</font></html>");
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

    private JPanel createTab(String title) {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel(title, JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(label, BorderLayout.CENTER);

        return panel;
    }
}
