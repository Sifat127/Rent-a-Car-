package gui;

import manager.CustomerManager;
import model.Customer;
import utility.FileHandler;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class CustomerProfilePanel extends JPanel {

    private final Customer customer;
    private final CustomerManager customerManager;

    private JTextField nameField;
    private JTextField usernameField;
    private JTextField phoneField;
    private JPasswordField passwordField;

    public CustomerProfilePanel(Customer customer,
                                CustomerManager customerManager) {
        this.customer = customer;
        this.customerManager = customerManager;

        setLayout(new GridBagLayout());
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        CyberCard profileCard = new CyberCard(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel titleLabel = new JLabel("USER // PROFILE");
        titleLabel.setFont(UITheme.FONT_H1);
        titleLabel.setForeground(UITheme.CYAN);

        nameField = new CyberTextField(20);
        nameField.setText(customer.getFullName());

        usernameField = new CyberTextField(20);
        usernameField.setText(customer.getUsername());
        usernameField.setEditable(false);

        phoneField = new CyberTextField(20);
        phoneField.setText(customer.getPhone());

        passwordField = new CyberPasswordField(20);
        JButton updateButton = UITheme.primaryButton("UPDATE PROFILE");

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        profileCard.add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(12, 8, 12, 8);
        profileCard.add(createLoyaltyCard(), gbc);
        gbc.insets = new Insets(8, 8, 8, 8);

        addFieldRow(profileCard, gbc, 2, "Full Name:", nameField);
        addFieldRow(profileCard, gbc, 3, "Username:", usernameField);
        addFieldRow(profileCard, gbc, 4, "Phone:", phoneField);
        addFieldRow(profileCard, gbc, 5, "New Password:", passwordField);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        profileCard.add(updateButton, gbc);

        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.weightx = 1;
        outer.weighty = 1;
        outer.fill = GridBagConstraints.HORIZONTAL;
        outer.anchor = GridBagConstraints.NORTH;
        add(profileCard, outer);

        updateButton.addActionListener(event -> updateProfile());
    }

    private JPanel createLoyaltyCard() {
        CyberCard card = new CyberCard(new BorderLayout(8, 10));

        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        JLabel title = new JLabel("LOYALTY STATUS");
        title.setFont(UITheme.FONT_BUTTON);
        title.setForeground(UITheme.MUTED);

        JLabel tierBadge = new JLabel(customer.getLoyaltyTier().toUpperCase());
        tierBadge.setFont(UITheme.FONT_BUTTON);
        tierBadge.setForeground(tierColor(customer.getLoyaltyTier()));
        tierBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(tierColor(
                        customer.getLoyaltyTier())),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        JLabel accountStatus = new JLabel(customer.isBlacklisted()
                ? "ACCOUNT RESTRICTED" : "ACCOUNT ACTIVE");
        accountStatus.setFont(UITheme.FONT_SMALL);
        accountStatus.setForeground(customer.isBlacklisted()
                ? UITheme.DANGER : UITheme.SUCCESS);
        header.add(title, BorderLayout.WEST);
        header.add(tierBadge, BorderLayout.CENTER);
        header.add(accountStatus, BorderLayout.EAST);

        int points = customer.getLoyaltyPoints();
        int progressMaximum;
        int progressValue;
        String progressText;
        if (points >= 100) {
            progressMaximum = 100;
            progressValue = 100;
            progressText = "Top tier achieved";
        } else if (points >= 50) {
            progressMaximum = 50;
            progressValue = points - 50;
            progressText = (100 - points) + " points to Gold";
        } else {
            progressMaximum = 50;
            progressValue = points;
            progressText = (50 - points) + " points to Silver";
        }

        JLabel pointsLabel = new JLabel(points + " loyalty points");
        pointsLabel.setFont(UITheme.FONT_BODY);
        pointsLabel.setForeground(UITheme.TEXT);
        JProgressBar progressBar = new JProgressBar(0, progressMaximum);
        progressBar.setValue(progressValue);
        progressBar.setStringPainted(true);
        progressBar.setString(progressText);
        progressBar.setForeground(UITheme.CYAN);
        progressBar.setBackground(UITheme.FIELD);
        progressBar.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        JPanel details = new JPanel(new BorderLayout(4, 8));
        details.setOpaque(false);
        details.add(pointsLabel, BorderLayout.NORTH);
        details.add(progressBar, BorderLayout.CENTER);
        card.add(header, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);

        if (customer.isBlacklisted()) {
            JLabel warning = new JLabel(
                    "New bookings are disabled while this account is restricted.");
            warning.setFont(UITheme.FONT_SMALL);
            warning.setForeground(UITheme.DANGER);
            warning.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.DANGER),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            card.add(warning, BorderLayout.SOUTH);
        }
        return card;
    }

    private void addFieldRow(JPanel card, GridBagConstraints gbc, int row,
                             String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(UITheme.TEXT);
        label.setFont(UITheme.FONT_BODY);
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        card.add(label, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        card.add(field, gbc);
    }

    private Color tierColor(String tier) {
        if ("Gold".equalsIgnoreCase(tier)) {
            return UITheme.WARNING;
        }
        if ("Silver".equalsIgnoreCase(tier)) {
            return UITheme.CYAN;
        }
        return UITheme.MUTED;
    }

    private void updateProfile() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || phone.isEmpty()) {
            ToastNotification.show(this, "Name and phone cannot be empty.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        String newPassword = password.isEmpty()
                ? customer.getPassword() : password;
        boolean updated = customerManager.updateCustomer(
                customer.getUserId(), name, phone, newPassword);
        if (!updated) {
            ToastNotification.show(this,
                    "Profile could not be updated. Please try again.",
                    ToastNotification.ToastType.ERROR);
            return;
        }

        FileHandler.saveCustomers(customerManager);
        passwordField.setText("");
        ToastNotification.show(this, "Profile updated successfully.",
                ToastNotification.ToastType.SUCCESS);
    }
}
