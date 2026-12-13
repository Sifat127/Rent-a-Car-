package gui;

import manager.RentalManager;
import manager.VehicleManager;
import manager.CustomerManager;
import model.Rental;
import model.Vehicle;
import utility.CsvExporter;
import utility.FileHandler;
import utility.InvoiceGenerator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;

public class RentalPanel extends JPanel {

    private final RentalManager rentalManager;
    private final VehicleManager vehicleManager;
    private final CustomerManager customerManager;

    private JTable rentalTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterBox;

    public RentalPanel(RentalManager rentalManager,
                       VehicleManager vehicleManager) {
        this(rentalManager, vehicleManager, null);
    }

    public RentalPanel(RentalManager rentalManager,
                       VehicleManager vehicleManager,
                       CustomerManager customerManager) {
        this.rentalManager = rentalManager;
        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] columns = {
            "Rental ID", "Customer", "Vehicle", "Rental Date", "Return Date",
            "Days", "Final Total (BDT)", "Status"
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
        topPanel.add(new JLabel("Show:"));
        topPanel.add(filterBox);
        topPanel.add(filterButton);
        topPanel.add(refreshButton);

        JPanel northPanel = new JPanel(new BorderLayout(8, 8));
        northPanel.setOpaque(false);
        northPanel.add(UITheme.sectionHeading("RENTALS // OPERATIONS",
                "Inspect returns, review invoices, and export rental records"),
                BorderLayout.NORTH);
        northPanel.add(topPanel, BorderLayout.SOUTH);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);
        JButton returnButton = UITheme.successButton("PROCESS RETURN");
        JButton invoiceButton = UITheme.secondaryButton("VIEW / PRINT INVOICE");
        JButton exportButton = UITheme.secondaryButton("EXPORT CSV");
        actionPanel.add(exportButton);
        actionPanel.add(invoiceButton);
        actionPanel.add(returnButton);

        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.SOUTH);

        filterButton.addActionListener(event -> applyFilter());
        refreshButton.addActionListener(event -> applyFilter());
        returnButton.addActionListener(event -> processReturn());
        invoiceButton.addActionListener(event -> openSelectedInvoice());
        exportButton.addActionListener(event -> exportRentals());
        refreshTable();
    }

    private void refreshTable() {
        applyFilter();
    }

    private void applyFilter() {
        tableModel.setRowCount(0);
        String filter = String.valueOf(filterBox.getSelectedItem());
        for (Rental rental : rentalManager.getAllRentals()) {
            if ("All Rentals".equals(filter)
                    || filter.equalsIgnoreCase(rental.getStatus())) {
                addRentalRow(rental);
            }
        }
    }

    private void addRentalRow(Rental rental) {
        Object[] row = {
            rental.getRentalId(),
            rental.getCustomer().getFullName(),
            rental.getVehicle().getBrand() + " "
                    + rental.getVehicle().getModel(),
            rental.getRentalDate(),
            rental.getReturnDate(),
            rental.getRentalDays(),
            rental.getFinalTotal(),
            rental.getStatus()
        };
        tableModel.addRow(row);
    }

    private Rental selectedRental() {
        int row = rentalTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return rentalManager.findRental(
                String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private void processReturn() {
        Rental rental = selectedRental();
        if (rental == null) {
            ToastNotification.show(this, "Select a rental first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }
        if (!"ACTIVE".equalsIgnoreCase(rental.getStatus())) {
            ToastNotification.show(this, "This rental is already completed.",
                    ToastNotification.ToastType.WARNING);
            return;
        }
        new ReturnInspectionDialog(rental).setVisible(true);
    }

    private void openSelectedInvoice() {
        Rental rental = selectedRental();
        if (rental == null) {
            ToastNotification.show(this, "Select a rental first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        try {
            Path invoicePath = InvoiceGenerator.generateHtmlInvoice(rental);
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
                    "Invoice could not be created: " + exception.getMessage(),
                    ToastNotification.ToastType.ERROR);
        }
    }

    private void exportRentals() {
        Path target = CsvExporter.showExportDialog(this, "rentals.csv");
        if (target == null) {
            return;
        }
        try {
            CsvExporter.exportRentals(rentalManager.getAllRentals(), target);
            ToastNotification.show(this, "Rental CSV exported successfully.",
                    ToastNotification.ToastType.SUCCESS);
        } catch (IOException exception) {
            ToastNotification.show(this,
                    "Rental CSV export failed: " + exception.getMessage(),
                    ToastNotification.ToastType.ERROR);
        }
    }

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%,.2f", amount);
    }

    private final class ReturnInspectionDialog extends JDialog {

        private final Rental rental;
        private final JComboBox<String> fuelBox;
        private final JComboBox<String> conditionBox;
        private final JTextField damageFeeField;
        private final JLabel overdueLabel;
        private final JLabel originalTotalLabel;
        private final JLabel fuelFeeLabel;
        private final JLabel damageFeeLabel;
        private final JLabel lateFeeLabel;
        private final JLabel finalTotalLabel;
        private final JLabel validationLabel;
        private final JButton confirmButton;
        private double currentDamageFee;
        private double currentFuelFee;
        private double currentLateFee;
        private long currentOverdueDays;
        private boolean damageFeeValid = true;

        private ReturnInspectionDialog(Rental rental) {
            super(SwingUtilities.getWindowAncestor(RentalPanel.this),
                    "RETURN INSPECTION", Dialog.ModalityType.APPLICATION_MODAL);
            this.rental = rental;
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            fuelBox = new JComboBox<>(new String[]{
                "Full (৳0)", "Half (+৳500)", "Low (+৳1000)"
            });
            conditionBox = new JComboBox<>(new String[]{
                "No Damage", "Minor Scratch", "Major Damage"
            });
            damageFeeField = new CyberTextField(12);
            UITheme.styleComboBox(fuelBox);
            UITheme.styleComboBox(conditionBox);
            UITheme.styleField(damageFeeField);
            damageFeeField.setEnabled(false);

            overdueLabel = valueLabel();
            originalTotalLabel = valueLabel();
            fuelFeeLabel = valueLabel();
            damageFeeLabel = valueLabel();
            lateFeeLabel = valueLabel();
            finalTotalLabel = valueLabel();
            finalTotalLabel.setFont(UITheme.FONT_H2);
            finalTotalLabel.setForeground(UITheme.CYAN);
            validationLabel = valueLabel();
            validationLabel.setForeground(UITheme.DANGER);
            confirmButton = UITheme.successButton("CONFIRM RETURN");

            setContentPane(buildContent());
            fuelBox.addActionListener(event -> updateSummary());
            conditionBox.addActionListener(event -> {
                boolean majorDamage = conditionBox.getSelectedIndex() == 2;
                damageFeeField.setEnabled(majorDamage);
                updateSummary();
            });
            damageFeeField.getDocument().addDocumentListener(
                    new DocumentListener() {
                        @Override
                        public void insertUpdate(DocumentEvent event) {
                            updateSummary();
                        }

                        @Override
                        public void removeUpdate(DocumentEvent event) {
                            updateSummary();
                        }

                        @Override
                        public void changedUpdate(DocumentEvent event) {
                            updateSummary();
                        }
                    });
            confirmButton.addActionListener(event -> confirmReturn());
            updateSummary();
            pack();
            setSize(Math.max(getWidth(), 580), Math.min(
                    Math.max(getHeight(), 560), 680));
            setLocationRelativeTo(RentalPanel.this);
        }

        private JPanel buildContent() {
            JPanel root = new JPanel(new BorderLayout(12, 12));
            root.setBackground(UITheme.BACKGROUND);
            root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(7, 6, 7, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 0;
            form.add(createFormLabel("Fuel Level"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(fuelBox, gbc);

            gbc.gridx = 0;
            gbc.gridy++;
            gbc.weightx = 0;
            form.add(createFormLabel("Body Condition"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(conditionBox, gbc);

            gbc.gridx = 0;
            gbc.gridy++;
            gbc.weightx = 0;
            form.add(createFormLabel("Major Damage Fee (BDT)"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(damageFeeField, gbc);

            gbc.gridx = 1;
            gbc.gridy++;
            form.add(validationLabel, gbc);

            JPanel summary = new CyberCard(new GridBagLayout());
            GridBagConstraints summaryGbc = new GridBagConstraints();
            summaryGbc.insets = new Insets(5, 6, 5, 6);
            summaryGbc.fill = GridBagConstraints.HORIZONTAL;
            summaryGbc.gridx = 0;
            summaryGbc.gridy = 0;
            summaryGbc.gridwidth = 2;
            summaryGbc.weightx = 1;
            JLabel title = createFormLabel("SETTLEMENT SUMMARY");
            title.setFont(UITheme.FONT_BUTTON);
            summary.add(title, summaryGbc);
            addSummaryRow(summary, summaryGbc, 1, "Overdue", overdueLabel);
            addSummaryRow(summary, summaryGbc, 2, "Original Total",
                    originalTotalLabel);
            addSummaryRow(summary, summaryGbc, 3, "Fuel Fee", fuelFeeLabel);
            addSummaryRow(summary, summaryGbc, 4, "Damage Fee",
                    damageFeeLabel);
            addSummaryRow(summary, summaryGbc, 5, "Late Fee", lateFeeLabel);
            addSummaryRow(summary, summaryGbc, 6, "Updated Final Total",
                    finalTotalLabel);

            JPanel center = new JPanel(new BorderLayout(10, 12));
            center.setOpaque(false);
            JLabel intro = new JLabel("Rental " + rental.getRentalId()
                    + "  //  " + rental.getVehicle().getBrand() + " "
                    + rental.getVehicle().getModel());
            intro.setFont(UITheme.FONT_H2);
            intro.setForeground(UITheme.CYAN);
            center.add(intro, BorderLayout.NORTH);
            JPanel content = new JPanel(new BorderLayout(10, 12));
            content.setOpaque(false);
            content.add(form, BorderLayout.NORTH);
            content.add(summary, BorderLayout.CENTER);
            center.add(content, BorderLayout.CENTER);
            root.add(center, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            buttons.setOpaque(false);
            JButton cancelButton = UITheme.secondaryButton("CANCEL");
            cancelButton.addActionListener(event -> dispose());
            buttons.add(cancelButton);
            buttons.add(confirmButton);
            root.add(buttons, BorderLayout.SOUTH);
            return root;
        }

        private void addSummaryRow(JPanel panel, GridBagConstraints original,
                                   int row, String label, JLabel value) {
            GridBagConstraints gbc = (GridBagConstraints) original.clone();
            gbc.gridwidth = 1;
            gbc.gridy = row;
            gbc.gridx = 0;
            gbc.weightx = 1;
            panel.add(createFormLabel(label), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0;
            gbc.anchor = GridBagConstraints.EAST;
            panel.add(value, gbc);
        }

        private void updateSummary() {
            currentOverdueDays = rental.calculateOverdueDays(LocalDate.now());
            currentLateFee = rental.calculateLateFee(LocalDate.now());
            currentFuelFee = fuelBox.getSelectedIndex() == 1
                    ? 500d : fuelBox.getSelectedIndex() == 2 ? 1000d : 0d;

            try {
                currentDamageFee = selectedDamageFee();
                damageFeeValid = true;
                validationLabel.setText(" ");
                confirmButton.setEnabled(true);
                damageFeeLabel.setText("৳ " + money(currentDamageFee));
                double finalTotal = roundCurrency(rental.getFinalTotal()
                        + currentFuelFee + currentDamageFee + currentLateFee);
                finalTotalLabel.setText("৳ " + money(finalTotal));
            } catch (NumberFormatException exception) {
                currentDamageFee = 0d;
                damageFeeValid = false;
                validationLabel.setText(
                        "Enter a valid non-negative damage fee.");
                confirmButton.setEnabled(false);
                damageFeeLabel.setText("—");
                finalTotalLabel.setText("—");
            }

            overdueLabel.setText(currentOverdueDays + " day(s)");
            originalTotalLabel.setText("৳ " + money(rental.getFinalTotal()));
            fuelFeeLabel.setText("৳ " + money(currentFuelFee));
            lateFeeLabel.setText("৳ " + money(currentLateFee));
        }

        private double selectedDamageFee() {
            switch (conditionBox.getSelectedIndex()) {
                case 1:
                    return 1000d;
                case 2:
                    String value = damageFeeField.getText().trim();
                    if (value.isEmpty()) {
                        throw new NumberFormatException(
                                "Damage fee is required.");
                    }
                    double fee = Double.parseDouble(value);
                    if (!Double.isFinite(fee) || fee < 0) {
                        throw new NumberFormatException(
                                "Damage fee must be non-negative.");
                    }
                    return fee;
                case 0:
                default:
                    return 0d;
            }
        }

        private void confirmReturn() {
            if (!damageFeeValid) {
                return;
            }
            if (!"ACTIVE".equalsIgnoreCase(rental.getStatus())) {
                ToastNotification.show(RentalPanel.this,
                        "This rental has already been completed.",
                        ToastNotification.ToastType.WARNING);
                dispose();
                return;
            }

            LocalDate actualReturnDate = LocalDate.now();
            currentOverdueDays = rental.calculateOverdueDays(actualReturnDate);
            currentLateFee = rental.calculateLateFee(actualReturnDate);
            currentFuelFee = fuelBox.getSelectedIndex() == 1
                    ? 500d : fuelBox.getSelectedIndex() == 2 ? 1000d : 0d;
            try {
                currentDamageFee = selectedDamageFee();
            } catch (NumberFormatException exception) {
                updateSummary();
                return;
            }

            String fuel = fuelBox.getSelectedIndex() == 1 ? "Half"
                    : fuelBox.getSelectedIndex() == 2 ? "Low" : "Full";
            String condition = String.valueOf(conditionBox.getSelectedItem());
            double updatedTotal = roundCurrency(rental.getFinalTotal()
                    + currentFuelFee + currentDamageFee + currentLateFee);
            String notes = "Fuel:" + fuel + ";Damage:" + condition
                    + (currentOverdueDays > 0
                            ? ";Overdue:" + currentOverdueDays + "d" : "");

            rental.setFinalTotal(updatedTotal);
            rental.setInspectionNotes(notes);
            rental.setStatus("COMPLETED");
            Vehicle vehicle = rental.getVehicle();
            if (vehicle != null && !vehicle.isUnderMaintenance()) {
                vehicle.setStatus("Available");
            }
            if (currentOverdueDays == 0 && "No Damage".equals(condition)) {
                rental.getCustomer().addLoyaltyPoints(10);
            }

            boolean rentalsSaved =
                    FileHandler.saveRentalsWithResult(rentalManager);
            boolean vehiclesSaved =
                    FileHandler.saveVehiclesWithResult(vehicleManager);
            boolean customersSaved = customerManager != null
                    && FileHandler.saveCustomersWithResult(customerManager);
            dispose();
            applyFilter();
            if (rentalsSaved && vehiclesSaved && customersSaved) {
                ToastNotification.show(RentalPanel.this,
                        "Return completed. Settlement: ৳" + money(updatedTotal),
                        ToastNotification.ToastType.SUCCESS);
            } else {
                ToastNotification.show(RentalPanel.this,
                        "Return completed in this session, but one or more "
                                + "records could not be saved.",
                        ToastNotification.ToastType.ERROR);
            }

            try {
                Path invoicePath =
                        InvoiceGenerator.generateHtmlInvoice(rental);
                int openInvoice = JOptionPane.showConfirmDialog(
                        RentalPanel.this,
                        "Return is complete. Open the updated invoice in your "
                                + "browser to view, print, or save as PDF?",
                        "Return Complete", JOptionPane.YES_NO_OPTION);
                if (openInvoice == JOptionPane.YES_OPTION
                        && !InvoiceGenerator.openInvoiceInBrowser(invoicePath)) {
                    ToastNotification.show(RentalPanel.this,
                            "Invoice created, but a browser could not be opened.",
                            ToastNotification.ToastType.WARNING);
                }
            } catch (IOException exception) {
                ToastNotification.show(RentalPanel.this,
                        "Return was saved, but the invoice could not be created: "
                                + exception.getMessage(),
                        ToastNotification.ToastType.ERROR);
            }
        }

        private JLabel createFormLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(UITheme.FONT_BODY);
            label.setForeground(UITheme.MUTED);
            return label;
        }

        private JLabel valueLabel() {
            JLabel label = new JLabel();
            label.setFont(UITheme.FONT_BODY);
            label.setForeground(UITheme.TEXT);
            return label;
        }

        private double roundCurrency(double amount) {
            return Math.round(amount * 100d) / 100d;
        }
    }
}
