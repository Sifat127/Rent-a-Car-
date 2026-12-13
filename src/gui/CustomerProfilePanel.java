package gui;

import javax.swing.*;
import java.awt.*;

import model.Customer;
import manager.CustomerManager;
import utility.FileHandler;

public class CustomerProfilePanel extends JPanel {

    private Customer customer;
    private CustomerManager customerManager;

    private JTextField nameField;
    private JTextField usernameField;
    private JTextField phoneField;
    private JPasswordField passwordField;

    public CustomerProfilePanel(Customer customer, CustomerManager customerManager) {

        this.customer = customer;
        this.customerManager = customerManager;

        setLayout(new GridBagLayout());
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("My Profile");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));

        nameField = new JTextField(customer.getFullName(), 20);

        usernameField = new JTextField(customer.getUsername(), 20);
        usernameField.setEditable(false);

        phoneField = new JTextField(customer.getPhone(), 20);

        passwordField = new JPasswordField(20);

        JButton updateButton = new JButton("Update Profile");

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridwidth = 1;

        // Full Name
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Full Name:"), gbc);

        gbc.gridx = 1;
        add(nameField, gbc);

        // Username
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        add(usernameField, gbc);

        // Phone
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("Phone:"), gbc);

        gbc.gridx = 1;
        add(phoneField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("New Password:"), gbc);

        gbc.gridx = 1;
        add(passwordField, gbc);

        // Update Button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        add(updateButton, gbc);

        updateButton.addActionListener(e -> updateProfile());
    }

    private void updateProfile() {

    String name = nameField.getText().trim();
    String phone = phoneField.getText().trim();
    String password = new String(passwordField.getPassword());

    if (name.isEmpty() || phone.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Name and phone cannot be empty.");
        return;
    }

    String newPassword = password.isEmpty()
            ? customer.getPassword()
            : password;

    customerManager.updateCustomer(
            customer.getUserId(),
            name,
            phone,
            newPassword
    );

    customer.setFullName(name);
    customer.setPhone(phone);
    customer.setPassword(newPassword);

    FileHandler.saveCustomers(customerManager);

    passwordField.setText("");

    JOptionPane.showMessageDialog(this,
            "Profile updated successfully!");
}
}