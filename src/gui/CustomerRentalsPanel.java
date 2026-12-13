package gui;

import manager.RentalManager;
import model.Customer;
import model.Rental;
import utility.InvoiceGenerator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;

public class CustomerRentalsPanel extends JPanel {

    private final Customer customer;
    private final RentalManager rentalManager;

    private JTable rentalTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterBox;

    public CustomerRentalsPanel(Customer customer,
                                RentalManager rentalManager) {
        this.customer = customer;
        this.rentalManager = rentalManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] columns = {
            "Rental ID", "Vehicle", "Rental Date", "Return Date", "Days",
            "Final Total (৳)", "Driver", "Promo", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rentalTable = new CyberTable(tableModel);
        UITheme.styleTable(rentalTable);

        JScrollPane scrollPane = new JScrollPane(rentalTable);
        UITheme.styleScrollPane(scrollPane);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topPanel.setOpaque(false);
        filterBox = new JComboBox<>(
                new String[]{"All Rentals", "Active", "Completed"});
        UITheme.styleComboBox(filterBox);
        JButton filterButton = UITheme.primaryButton("APPLY FILTER");
        JButton refreshButton = UITheme.secondaryButton("REFRESH");
        topPanel.add(new javax.swing.JLabel("Show:"));
        topPanel.add(filterBox);
        topPanel.add(filterButton);
        topPanel.add(refreshButton);

        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        northPanel.setOpaque(false);
        northPanel.add(UITheme.sectionHeading("RENTALS // MY HISTORY",
                "Track your current and completed rentals"), BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.SOUTH);

        JButton invoiceButton = UITheme.primaryButton("VIEW / PRINT INVOICE");
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        bottomPanel.add(invoiceButton);

        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        filterButton.addActionListener(event -> applyFilter());
        refreshButton.addActionListener(event -> applyFilter());
        invoiceButton.addActionListener(event -> openSelectedInvoice());
        applyFilter();
    }

    private void applyFilter() {
        tableModel.setRowCount(0);
        String filter = String.valueOf(filterBox.getSelectedItem());

        for (Rental rental : rentalManager.getAllRentals()) {
            boolean belongsToCustomer = rental.getCustomer() != null
                    && rental.getCustomer().getUserId() != null
                    && rental.getCustomer().getUserId().equalsIgnoreCase(
                            customer.getUserId());
            boolean matchesFilter = "All Rentals".equals(filter)
                    || filter.equalsIgnoreCase(rental.getStatus());
            if (belongsToCustomer && matchesFilter) {
                addRentalRow(rental);
            }
        }
    }

    private void addRentalRow(Rental rental) {
        String driver = rental.isWithDriver() ? "With Driver" : "Self-Drive";
        String promo = rental.getPromoCode();
        Object[] row = {
            rental.getRentalId(),
            rental.getVehicle().getBrand() + " "
                    + rental.getVehicle().getModel(),
            rental.getRentalDate(),
            rental.getReturnDate(),
            rental.getRentalDays(),
            rental.getFinalTotal(),
            driver,
            promo == null || promo.trim().isEmpty() ? "NONE" : promo,
            rental.getStatus()
        };
        tableModel.addRow(row);
    }

    private void openSelectedInvoice() {
        int selectedRow = rentalTable.getSelectedRow();
        if (selectedRow < 0) {
            ToastNotification.show(this, "Select a rental first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        String rentalId = String.valueOf(tableModel.getValueAt(selectedRow, 0));
        Rental rental = rentalManager.findRental(rentalId);
        if (rental == null) {
            ToastNotification.show(this,
                    "The selected rental could not be found.",
                    ToastNotification.ToastType.ERROR);
            return;
        }

        try {
            java.nio.file.Path invoicePath =
                    InvoiceGenerator.generateHtmlInvoice(rental);
            if (InvoiceGenerator.openInvoiceInBrowser(invoicePath)) {
                ToastNotification.show(this, "Invoice opened in your browser.",
                        ToastNotification.ToastType.SUCCESS);
            } else {
                ToastNotification.show(this,
                        "The invoice was created, but a browser could not be opened.",
                        ToastNotification.ToastType.WARNING);
            }
        } catch (IOException exception) {
            ToastNotification.show(this,
                    "The invoice could not be created: "
                            + exception.getMessage(),
                    ToastNotification.ToastType.ERROR);
        }
    }
}
