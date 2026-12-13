package gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import model.Customer;
import model.Rental;
import manager.CustomerManager;
import manager.RentalManager;
import utility.FileHandler;

public class CustomerPanel extends JPanel {

    private CustomerManager customerManager;
    private RentalManager rentalManager;

    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CustomerPanel(
            CustomerManager customerManager,
            RentalManager rentalManager) {

        this.customerManager = customerManager;
        this.rentalManager = rentalManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Table
        String[] columns = {
            "Customer ID", "Full Name", "Username", "Phone"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        UITheme.styleTable(customerTable);

        JScrollPane scrollPane = new JScrollPane(customerTable);

        // Search panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(18);
        UITheme.styleField(searchField);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        topPanel.add(new JLabel("Search Customer:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton updateButton = new JButton("Update Customer");
        JButton historyButton = new JButton("Rental History");
        JButton deleteButton = UITheme.secondaryButton("Delete customer");

        buttonPanel.add(updateButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(deleteButton);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Button actions
        searchButton.addActionListener(e -> searchCustomer());
        showAllButton.addActionListener(e -> refreshTable());
        updateButton.addActionListener(e -> updateCustomer());
        historyButton.addActionListener(e -> showRentalHistory());
        deleteButton.addActionListener(e -> deleteCustomer());

        refreshTable();
    }

    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Customer customer : customerManager.getAllCustomers()) {

            Object[] row = {
                customer.getUserId(),
                customer.getFullName(),
                customer.getUsername(),
                customer.getPhone()
            };

            tableModel.addRow(row);
        }
    }

    private void searchCustomer() {

        String keyword = searchField.getText().trim().toLowerCase();

        tableModel.setRowCount(0);

        for (Customer customer : customerManager.getAllCustomers()) {

            if (customer.getUserId().toLowerCase().contains(keyword) ||
                customer.getFullName().toLowerCase().contains(keyword) ||
                customer.getUsername().toLowerCase().contains(keyword) ||
                customer.getPhone().toLowerCase().contains(keyword)) {

                Object[] row = {
                    customer.getUserId(),
                    customer.getFullName(),
                    customer.getUsername(),
                    customer.getPhone()
                };

                tableModel.addRow(row);
            }
        }
    }

    private void updateCustomer() {

        int row = customerTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a customer first.");
            return;
        }

        String id = tableModel.getValueAt(row, 0).toString();

        Customer customer = customerManager.findCustomer(id);

        JTextField nameField = new JTextField(customer.getFullName());
        JTextField phoneField = new JTextField(customer.getPhone());
        JPasswordField passwordField = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Full Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);

        panel.add(new JLabel("New Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Customer",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this, "Name and phone cannot be empty.");
            return;
        }

        customer.setFullName(name);
        customer.setPhone(phone);

        // Change password only if a new password was entered
        if (!password.isEmpty()) {
            customer.setPassword(password);
        }

        FileHandler.saveCustomers(customerManager);

        refreshTable();

        JOptionPane.showMessageDialog(
                this, "Customer information updated successfully!");
    }

    private void deleteCustomer() {
        int row = customerTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer first.");
            return;
        }

        String customerId = tableModel.getValueAt(row, 0).toString();
        for (Rental rental : rentalManager.getAllRentals()) {
            if (rental.getCustomer().getUserId().equalsIgnoreCase(customerId)
                    && !rental.getStatus().equals("COMPLETED")) {
                JOptionPane.showMessageDialog(this,
                        "This customer has an active rental and cannot be deleted.");
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this customer? Completed rental history will remain linked.",
                "Delete Customer", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION
                && customerManager.deleteCustomer(customerId)) {
            FileHandler.saveCustomers(customerManager);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
        }
    }

    private void showRentalHistory() {

        int row = customerTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a customer first.");
            return;
        }

        String customerId = tableModel.getValueAt(row, 0).toString();

        StringBuilder history = new StringBuilder();

        for (Rental rental : rentalManager.getAllRentals()) {

            if (rental.getCustomer().getUserId().equals(customerId)) {

                history.append("Rental ID: ")
                        .append(rental.getRentalId())
                        .append("\nVehicle: ")
                        .append(rental.getVehicle().getBrand())
                        .append(" ")
                        .append(rental.getVehicle().getModel())
                        .append("\nRental Date: ")
                        .append(rental.getRentalDate())
                        .append("\nReturn Date: ")
                        .append(rental.getReturnDate())
                        .append("\nTotal Charge: ৳")
                        .append(rental.getRentalCharge())
                        .append("\nStatus: ")
                        .append(rental.getStatus())
                        .append("\n\n------------------------\n\n");
            }
        }

        if (history.length() == 0) {
            history.append("This customer has no rental history.");
        }

        JTextArea textArea = new JTextArea(history.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 350));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Customer Rental History",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
