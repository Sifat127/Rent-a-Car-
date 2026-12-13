package gui;

import manager.CustomerManager;
import manager.RentalManager;
import model.Customer;
import model.Rental;
import utility.FileHandler;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Locale;

public class CustomerPanel extends JPanel {

    private final CustomerManager customerManager;
    private final RentalManager rentalManager;

    private JTable customerTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public CustomerPanel(CustomerManager customerManager,
                         RentalManager rentalManager) {
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] columns = {
            "Customer ID", "Full Name", "Username", "Phone",
            "Loyalty (Tier)", "Account Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        customerTable = new CyberTable(tableModel);
        UITheme.styleTable(customerTable);

        JScrollPane scrollPane = new JScrollPane(customerTable);
        UITheme.styleScrollPane(scrollPane);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topPanel.setOpaque(false);
        searchField = new CyberTextField(18);
        UITheme.styleField(searchField);
        JButton searchButton = UITheme.primaryButton("SEARCH");
        JButton showAllButton = UITheme.secondaryButton("SHOW ALL");
        topPanel.add(new javax.swing.JLabel("Search Customer:"));
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(showAllButton);

        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        northPanel.setOpaque(false);
        northPanel.add(UITheme.sectionHeading("CUSTOMERS // DIRECTORY",
                "Review customer accounts, loyalty, and rental history"),
                BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.SOUTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        JButton updateButton = UITheme.primaryButton("UPDATE CUSTOMER");
        JButton historyButton = UITheme.secondaryButton("RENTAL HISTORY");
        JButton flagButton = UITheme.secondaryButton("FLAG / UNBLOCK");
        JButton deleteButton = UITheme.dangerButton("DELETE CUSTOMER");
        buttonPanel.add(updateButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(flagButton);
        buttonPanel.add(deleteButton);

        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> applyFilter());
        showAllButton.addActionListener(event -> {
            searchField.setText("");
            applyFilter();
        });
        updateButton.addActionListener(event -> updateCustomer());
        historyButton.addActionListener(event -> showRentalHistory());
        flagButton.addActionListener(event -> toggleBlacklist());
        deleteButton.addActionListener(event -> deleteCustomer());
        refreshTable();
    }

    private void refreshTable() {
        applyFilter();
    }

    private void applyFilter() {
        tableModel.setRowCount(0);
        String keyword = searchField.getText().trim().toLowerCase(Locale.ROOT);
        for (Customer customer : customerManager.getAllCustomers()) {
            if (matchesSearch(customer, keyword)) {
                tableModel.addRow(customerRow(customer));
            }
        }
    }

    private boolean matchesSearch(Customer customer, String keyword) {
        return keyword.isEmpty()
                || contains(customer.getUserId(), keyword)
                || contains(customer.getFullName(), keyword)
                || contains(customer.getUsername(), keyword)
                || contains(customer.getPhone(), keyword);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private Object[] customerRow(Customer customer) {
        return new Object[]{
            customer.getUserId(),
            customer.getFullName(),
            customer.getUsername(),
            customer.getPhone(),
            customer.getLoyaltyPoints() + " (" + customer.getLoyaltyTier() + ")",
            customer.isBlacklisted() ? "Blacklisted" : "Active"
        };
    }

    private Customer selectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return customerManager.findCustomer(
                String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private void updateCustomer() {
        Customer customer = selectedCustomer();
        if (customer == null) {
            ToastNotification.show(this, "Select a customer first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        JTextField nameField = new CyberTextField();
        nameField.setText(customer.getFullName());
        JTextField phoneField = new CyberTextField();
        phoneField.setText(customer.getPhone());
        JPasswordField passwordField = new CyberPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBackground(UITheme.SURFACE);
        form.add(new javax.swing.JLabel("Full Name:"));
        form.add(nameField);
        form.add(new javax.swing.JLabel("Phone:"));
        form.add(phoneField);
        form.add(new javax.swing.JLabel("New Password:"));
        form.add(passwordField);

        int result = JOptionPane.showConfirmDialog(this, form,
                "Update Customer", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (name.isEmpty() || phone.isEmpty()) {
            ToastNotification.show(this,
                    "Name and phone cannot be empty.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        String newPassword = password.isEmpty()
                ? customer.getPassword() : password;
        if (!customerManager.updateCustomer(customer.getUserId(), name,
                phone, newPassword)) {
            ToastNotification.show(this,
                    "Customer information could not be updated.",
                    ToastNotification.ToastType.ERROR);
            return;
        }

        if (!FileHandler.saveCustomersWithResult(customerManager)) {
            ToastNotification.show(this,
                    "Customer changes could not be saved.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        refreshTable();
        ToastNotification.show(this, "Customer information updated.",
                ToastNotification.ToastType.SUCCESS);
    }

    private void toggleBlacklist() {
        Customer customer = selectedCustomer();
        if (customer == null) {
            ToastNotification.show(this, "Select a customer first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        boolean willBlacklist = !customer.isBlacklisted();
        String action = willBlacklist ? "blacklist" : "unblock";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to " + action + " "
                        + customer.getFullName() + "?",
                "Confirm Account Status Change",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        customer.setBlacklisted(willBlacklist);
        if (!FileHandler.saveCustomersWithResult(customerManager)) {
            customer.setBlacklisted(!willBlacklist);
            ToastNotification.show(this,
                    "Account status could not be saved.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        refreshTable();
        ToastNotification.show(this,
                willBlacklist
                        ? "Customer is now blocked from new bookings."
                        : "Customer account has been unblocked.",
                ToastNotification.ToastType.SUCCESS);
    }

    private void deleteCustomer() {
        Customer customer = selectedCustomer();
        if (customer == null) {
            ToastNotification.show(this, "Select a customer first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        for (Rental rental : rentalManager.getAllRentals()) {
            if (rental.getCustomer() != null
                    && rental.getCustomer().getUserId() != null
                    && rental.getCustomer().getUserId().equalsIgnoreCase(
                            customer.getUserId())
                    && !"COMPLETED".equalsIgnoreCase(rental.getStatus())) {
                ToastNotification.show(this,
                        "A customer with an active rental cannot be deleted.",
                        ToastNotification.ToastType.WARNING);
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this customer? Completed rental history will remain linked.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (customerManager.deleteCustomer(customer.getUserId())) {
            if (!FileHandler.saveCustomersWithResult(customerManager)) {
                customerManager.registerCustomer(customer);
                refreshTable();
                ToastNotification.show(this,
                        "Customer deletion could not be saved.",
                        ToastNotification.ToastType.ERROR);
                return;
            }
            refreshTable();
            ToastNotification.show(this, "Customer deleted successfully.",
                    ToastNotification.ToastType.SUCCESS);
        } else {
            ToastNotification.show(this, "Customer could not be deleted.",
                    ToastNotification.ToastType.ERROR);
        }
    }

    private void showRentalHistory() {
        Customer customer = selectedCustomer();
        if (customer == null) {
            ToastNotification.show(this, "Select a customer first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        StringBuilder history = new StringBuilder();
        for (Rental rental : rentalManager.getAllRentals()) {
            if (rental.getCustomer() != null
                    && rental.getCustomer().getUserId() != null
                    && rental.getCustomer().getUserId().equalsIgnoreCase(
                            customer.getUserId())) {
                history.append("Rental ID: ").append(rental.getRentalId())
                        .append("\nVehicle: ")
                        .append(rental.getVehicle().getBrand()).append(" ")
                        .append(rental.getVehicle().getModel())
                        .append("\nRental Date: ").append(rental.getRentalDate())
                        .append("\nReturn Date: ").append(rental.getReturnDate())
                        .append("\nFinal Total: ৳")
                        .append(rental.getFinalTotal())
                        .append("\nStatus: ").append(rental.getStatus())
                        .append("\n\n------------------------\n\n");
            }
        }

        if (history.length() == 0) {
            history.append("This customer has no rental history.");
        }
        JTextArea textArea = new JTextArea(history.toString());
        textArea.setEditable(false);
        textArea.setFont(UITheme.FONT_BODY);
        textArea.setBackground(UITheme.FIELD);
        textArea.setForeground(UITheme.TEXT);
        textArea.setCaretColor(UITheme.CYAN);
        JScrollPane scrollPane = new JScrollPane(textArea);
        UITheme.styleScrollPane(scrollPane);
        scrollPane.setPreferredSize(new Dimension(450, 350));
        JOptionPane.showMessageDialog(this, scrollPane,
                "Customer Rental History", JOptionPane.INFORMATION_MESSAGE);
    }
}
