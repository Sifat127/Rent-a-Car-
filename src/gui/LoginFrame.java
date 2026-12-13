package gui;

import javax.swing.*;
import java.awt.*;
import model.*;
import manager.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    private CustomerManager customerManager;
    private VehicleManager vehicleManager;
    private RentalManager rentalManager;
    private Admin admin;
    private PromoManager promoManager;

    public LoginFrame( CustomerManager customerManager,
        VehicleManager vehicleManager,
        RentalManager rentalManager,
        Admin admin) {
        this(customerManager, vehicleManager, rentalManager, admin,
                new PromoManager());
    }

    public LoginFrame(CustomerManager customerManager,
                      VehicleManager vehicleManager,
                      RentalManager rentalManager,
                      Admin admin,
                      PromoManager promoManager) {
        this.customerManager = customerManager;
        this.vehicleManager = vehicleManager;
        this.rentalManager = rentalManager;
        this.admin = admin;
        this.promoManager = promoManager == null
                ? new PromoManager() : promoManager;
        UITheme.init();
        setTitle("Rent a Car - Sign in");
        setSize(920, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        CyberGridPanel root = new CyberGridPanel(new BorderLayout(24, 24));
        root.setBorder(BorderFactory.createEmptyBorder(34, 34, 34, 34));

        JPanel brand = new JPanel();
        brand.setBackground(new Color(17, 20, 32, 235));
        brand.setOpaque(false);
        brand.setPreferredSize(new Dimension(390, 620));
        brand.setLayout(new GridBagLayout());
        JPanel brandContent = new JPanel();
        brandContent.setOpaque(false);
        brandContent.setLayout(new BoxLayout(brandContent, BoxLayout.Y_AXIS));
        JLabel mark = new JLabel("[ RW ]");
        mark.setForeground(UITheme.CYAN);
        mark.setFont(UITheme.FONT_H1);
        mark.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel name = new JLabel("Rent a Car");
        name.setForeground(UITheme.TEXT);
        name.setFont(UITheme.FONT_H1);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tagline = new JLabel("<html><body style='width:230px'>Move freely. Manage every journey from one premium workspace.</body></html>");
        tagline.setForeground(UITheme.MUTED);
        tagline.setFont(UITheme.FONT_BODY);
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandContent.add(mark);
        brandContent.add(Box.createVerticalStrut(10));
        brandContent.add(name);
        brandContent.add(Box.createVerticalStrut(18));
        brandContent.add(tagline);
        brand.add(brandContent);

        CyberCard form = new CyberCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 54, 5, 54);

        JLabel heading = new JLabel("Welcome back");
        heading.setFont(UITheme.FONT_H1);
        heading.setForeground(UITheme.TEXT);
        JLabel sub = new JLabel("Sign in to your workspace");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.MUTED);
        gbc.gridy = 0; form.add(heading, gbc);
        gbc.gridy = 1; form.add(sub, gbc);
        gbc.gridy = 2; form.add(Box.createVerticalStrut(18), gbc);

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(UITheme.FONT_BUTTON);
        gbc.gridy = 3; form.add(userLabel, gbc);
        usernameField = new CyberTextField();
        UITheme.styleField(usernameField);
        gbc.gridy = 4; form.add(usernameField, gbc);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UITheme.FONT_BUTTON);
        gbc.gridy = 5; form.add(passLabel, gbc);
        passwordField = new CyberPasswordField();
        UITheme.styleField(passwordField);
        gbc.gridy = 6; form.add(passwordField, gbc);

        JLabel roleLabel = new JLabel("Continue as");
        roleLabel.setFont(UITheme.FONT_BUTTON);
        gbc.gridy = 7; form.add(roleLabel, gbc);
        roleBox = new JComboBox<>(new String[]{"Admin", "Customer"});
        UITheme.styleComboBox(roleBox);
        gbc.gridy = 8; form.add(roleBox, gbc);

        JButton loginButton = UITheme.primaryButton("Sign in");
        gbc.gridy = 9; gbc.insets = new Insets(18, 54, 5, 54); form.add(loginButton, gbc);
        JButton registerButton = UITheme.secondaryButton("Create customer account");
        gbc.gridy = 10; gbc.insets = new Insets(5, 54, 5, 54); form.add(registerButton, gbc);

        root.add(brand, BorderLayout.WEST);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> new RegisterFrame(customerManager));
        getRootPane().setDefaultButton(loginButton);

        setVisible(true);
    }

    private void login() {

        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        String role = (String) roleBox.getSelectedItem();

        if (role.equals("Admin")) {

            if (admin.getPassword().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Administrator login is not configured. Set the "
                        + "RENTWHEELS_ADMIN_PASSWORD environment variable "
                        + "and restart the application.");
                return;
            }

            if (admin.getUsername().equals(username) &&
                admin.getPassword().equals(password)) {

                dispose();

                new AdminDashboard(
                        admin,
                        vehicleManager,
                        customerManager,
                        rentalManager,
                        promoManager);

            } else {

                JOptionPane.showMessageDialog(this, "Invalid Admin Credentials!");
            }

        } else {

            Customer customer = customerManager.findByUsername(username);

            if (customer != null &&
                customer.getPassword().equals(password)) {

                dispose();

            new CustomerDashboard(
                    customer,
                    vehicleManager,
                    customerManager,
                    rentalManager,
                    admin,
                    promoManager
                );

            } else {

                JOptionPane.showMessageDialog(this, "Invalid Customer Credentials!");
            }
        }
    }
}
