package gui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import model.Admin;
import manager.*;

public class AdminDashboard extends JFrame {

    private Admin admin;

    private VehicleManager vehicleManager;
    private CustomerManager customerManager;
    private RentalManager rentalManager;
    private PromoManager promoManager;

    public AdminDashboard(
            Admin admin,
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager) {
        this(admin, vehicleManager, customerManager, rentalManager,
                new PromoManager());
    }

    public AdminDashboard(
            Admin admin,
            VehicleManager vehicleManager,
            CustomerManager customerManager,
            RentalManager rentalManager,
            PromoManager promoManager) {

        UITheme.init();
        this.admin = admin;
        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;
        this.promoManager = promoManager == null
                ? new PromoManager() : promoManager;

        setTitle("Rent a Car - Admin workspace");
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
        JLabel workspaceLabel = new JLabel("ADMIN CONSOLE");
        workspaceLabel.setForeground(UITheme.MUTED);
        workspaceLabel.setFont(UITheme.FONT_SMALL);
        workspaceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(workspaceLabel);
        sidebar.add(Box.createVerticalStrut(34));

        CyberCardHost content = new CyberCardHost();
        ReportsPanel reports = new ReportsPanel(vehicleManager,
                customerManager, rentalManager, this.promoManager);
        content.add(reports, "Overview");
        content.add(new VehiclePanel(vehicleManager, rentalManager), "Vehicles");
        content.add(new CustomerPanel(customerManager, rentalManager), "Customers");
        content.add(new RentalPanel(rentalManager, vehicleManager,
                customerManager), "Rentals");

        String[] names = {"Overview", "Vehicles", "Customers", "Rentals"};
        ArrayList<CyberSidebarButton> navButtons = new ArrayList<>();
        for (String name : names) {
            CyberSidebarButton item = new CyberSidebarButton(name);
            item.setAlignmentX(Component.CENTER_ALIGNMENT);
            item.setActive(name.equals("Overview"));
            navButtons.add(item);
            item.addActionListener(e -> {
                content.showCard(name);
                for (CyberSidebarButton navButton : navButtons) {
                    navButton.setActive(navButton == item);
                }
            });
            sidebar.add(item);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(UITheme.identityPanel(admin.getFullName(), "ADMINISTRATOR"));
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

    private JPanel createTab(String title) {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel label = new JLabel(title, JLabel.CENTER);
        label.setFont(UITheme.FONT_H2);
        label.setForeground(UITheme.CYAN);

        panel.add(label, BorderLayout.CENTER);

        return panel;
    }
}
