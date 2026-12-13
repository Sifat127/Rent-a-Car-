package gui;

import javax.swing.*;
import java.awt.*;

import model.Customer;
import manager.CustomerManager;
import utility.FileHandler;

public class RegisterFrame extends JFrame {

    private JTextField nameField;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField phoneField;

    private CustomerManager customerManager;

    public RegisterFrame(CustomerManager customerManager) {

        UITheme.init();
        this.customerManager = customerManager;

        setTitle("Rent a Car - Create account");
        setSize(520, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        CyberGridPanel root = new CyberGridPanel(new GridBagLayout());
        CyberCard panel = new CyberCard(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Create your account");
        title.setFont(UITheme.FONT_H1);
        title.setForeground(UITheme.TEXT);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridwidth = 1;

        // Full Name
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Full Name:"), gbc);

        nameField = new CyberTextField(15);
        UITheme.styleField(nameField);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        // Username
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);

        usernameField = new CyberTextField(15);
        UITheme.styleField(usernameField);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Password
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);

        passwordField = new CyberPasswordField(15);
        UITheme.styleField(passwordField);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        // Phone
        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(new JLabel("Phone:"), gbc);

        phoneField = new CyberTextField(15);
        UITheme.styleField(phoneField);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        // Register Button
        JButton registerButton = UITheme.primaryButton("Create account");

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;

        panel.add(registerButton, gbc);

        root.add(panel);
        setContentPane(root);

        registerButton.addActionListener(e -> registerCustomer());

        setVisible(true);
    }

    private void registerCustomer() {

        String name = nameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String phone = phoneField.getText().trim();

        if (name.isEmpty() || username.isEmpty()
                || password.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Please fill in all fields.");

            return;
        }
        if (name.length() < 3) {
            JOptionPane.showMessageDialog(this, "Full name must be at least 3 characters.");
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
            return;
        }
        if (!phone.matches("\\+?[0-9][0-9 -]{7,14}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number.");
            return;
        }

        String customerId = String.format(
                "C%03d",
                customerManager.getAllCustomers().size() + 1
        );

        Customer customer = new Customer(
                customerId,
                name,
                username,
                password,
                phone
        );

        if (customerManager.registerCustomer(customer)) {

            FileHandler.saveCustomers(customerManager);

            JOptionPane.showMessageDialog(
                    this,
                    "Registration successful!\nYour Customer ID: " + customerId
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Username or Customer ID already exists."
            );
        }
    }
}
