package gui;

import manager.PromoManager;
import manager.RentalManager;
import manager.VehicleManager;
import model.Customer;
import model.PromoCode;
import model.Rental;
import model.Vehicle;
import utility.FileHandler;
import utility.InvoiceGenerator;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AvailableVehiclesPanel extends JPanel {

    private final Customer customer;
    private final VehicleManager vehicleManager;
    private final RentalManager rentalManager;
    private final PromoManager promoManager;

    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> sortBox;
    private JButton bookButton;

    public AvailableVehiclesPanel(Customer customer,
                                  VehicleManager vehicleManager,
                                  RentalManager rentalManager) {
        this(customer, vehicleManager, rentalManager, new PromoManager());
    }

    public AvailableVehiclesPanel(Customer customer,
                                  VehicleManager vehicleManager,
                                  RentalManager rentalManager,
                                  PromoManager promoManager) {
        this.customer = customer;
        this.vehicleManager = vehicleManager;
        this.rentalManager = rentalManager;
        this.promoManager = promoManager == null
                ? new PromoManager() : promoManager;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        String[] columns = {
            "Vehicle ID", "Category", "Brand", "Model",
            "Daily Rate (BDT)", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new CyberTable(tableModel);
        vehicleTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        UITheme.styleTable(vehicleTable);
        vehicleTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateBookButton();
            }
        });

        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        UITheme.styleScrollPane(scrollPane);

        JPanel northPanel = new JPanel(new BorderLayout(8, 12));
        northPanel.setOpaque(false);
        northPanel.add(UITheme.sectionHeading("VEHICLES // AVAILABLE",
                "Search and filter available vehicles, then configure your booking"),
                BorderLayout.NORTH);
        northPanel.add(createFilterToolbar(), BorderLayout.SOUTH);

        bookButton = UITheme.primaryButton("BOOK SELECTED VEHICLE");
        JButton refreshButton = UITheme.secondaryButton("REFRESH");
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);
        buttonPanel.add(bookButton);

        add(northPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        bookButton.addActionListener(event -> bookVehicle());
        refreshButton.addActionListener(event -> applyFilters());
        updateBookButton();
        applyFilters();
    }

    private JPanel createFilterToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        toolbar.setOpaque(false);

        searchField = new CyberTextField(16);
        UITheme.styleField(searchField);
        categoryFilter = new JComboBox<>(
                new String[]{"All", "Car", "Bike", "Truck", "Van"});
        UITheme.styleComboBox(categoryFilter);
        sortBox = new JComboBox<>(new String[]{
            "Default", "Price: Low to High", "Price: High to Low"
        });
        UITheme.styleComboBox(sortBox);

        toolbar.add(createToolbarLabel("Search"));
        toolbar.add(searchField);
        toolbar.add(createToolbarLabel("Category"));
        toolbar.add(categoryFilter);
        toolbar.add(createToolbarLabel("Sort By"));
        toolbar.add(sortBox);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilters();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilters();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyFilters();
            }
        });
        categoryFilter.addActionListener(event -> applyFilters());
        sortBox.addActionListener(event -> applyFilters());
        return toolbar;
    }

    private JLabel createToolbarLabel(String text) {
        JLabel label = new JLabel(text + ":");
        label.setForeground(UITheme.MUTED);
        label.setFont(UITheme.FONT_SMALL);
        return label;
    }

    private void applyFilters() {
        if (tableModel == null) {
            return;
        }

        String keyword = searchField == null ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);
        String selectedCategory = categoryFilter == null ? "All"
                : String.valueOf(categoryFilter.getSelectedItem());
        String selectedSort = sortBox == null ? "Default"
                : String.valueOf(sortBox.getSelectedItem());
        List<Vehicle> matchingVehicles = new ArrayList<>();

        for (Vehicle vehicle : vehicleManager.getAllVehicles()) {
            if (!vehicle.isAvailable()) {
                continue;
            }
            if (!"All".equals(selectedCategory)
                    && !selectedCategory.equalsIgnoreCase(vehicle.getCategory())) {
                continue;
            }
            if (!matchesSearch(vehicle, keyword)) {
                continue;
            }
            matchingVehicles.add(vehicle);
        }

        if ("Price: Low to High".equals(selectedSort)) {
            matchingVehicles.sort(Comparator.comparingDouble(
                    Vehicle::getDailyRate));
        } else if ("Price: High to Low".equals(selectedSort)) {
            matchingVehicles.sort(Comparator.comparingDouble(
                    Vehicle::getDailyRate).reversed());
        }

        tableModel.setRowCount(0);
        for (Vehicle vehicle : matchingVehicles) {
            tableModel.addRow(new Object[]{
                vehicle.getVehicleId(),
                vehicle.getCategory(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getDailyRate(),
                vehicle.getStatus()
            });
        }
        updateBookButton();
    }

    private boolean matchesSearch(Vehicle vehicle, String keyword) {
        if (keyword.isEmpty()) {
            return true;
        }
        return containsIgnoreCase(vehicle.getVehicleId(), keyword)
                || containsIgnoreCase(vehicle.getBrand(), keyword)
                || containsIgnoreCase(vehicle.getModel(), keyword)
                || containsIgnoreCase(vehicle.getRegistrationNumber(), keyword);
    }

    private boolean containsIgnoreCase(String value, String keyword) {
        return value != null
                && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private void updateBookButton() {
        if (bookButton == null) {
            return;
        }
        int selectedRow = vehicleTable == null
                ? -1 : vehicleTable.getSelectedRow();
        bookButton.setEnabled(selectedRow >= 0);
    }

    private void bookVehicle() {
        if (customer == null) {
            ToastNotification.show(this, "Customer session is unavailable.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        if (customer.isBlacklisted()) {
            ToastNotification.show(this,
                    "This account is restricted from making new bookings.",
                    ToastNotification.ToastType.ERROR);
            return;
        }

        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            ToastNotification.show(this, "Select an available vehicle first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        String vehicleId = String.valueOf(tableModel.getValueAt(row, 0));
        Vehicle vehicle = vehicleManager.findVehicle(vehicleId);
        if (vehicle == null || !vehicle.isAvailable()) {
            ToastNotification.show(this,
                    "This vehicle is no longer available.",
                    ToastNotification.ToastType.WARNING);
            applyFilters();
            return;
        }

        new BookingDialog(vehicle).setVisible(true);
    }

    private String nextRentalId() {
        int sequence = rentalManager.getAllRentals().size() + 1;
        String rentalId;
        do {
            rentalId = String.format(Locale.ROOT, "R%03d", sequence++);
        } while (rentalManager.findRental(rentalId) != null);
        return rentalId;
    }

    private static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    private static LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static String formatMoney(double amount) {
        return String.format(Locale.ROOT, "%,.2f", amount);
    }

    private final class BookingDialog extends JDialog {

        private final Vehicle vehicle;
        private final JSpinner startDateSpinner;
        private final JSpinner durationSpinner;
        private final JLabel endDateValue;
        private final JLabel dateStatus;
        private final JRadioButton selfDriveButton;
        private final JRadioButton withDriverButton;
        private final JCheckBox helmetAddon;
        private final JCheckBox babySeatAddon;
        private final JCheckBox fuelAddon;
        private final JCheckBox airportAddon;
        private final JTextField promoField;
        private final JLabel promoStatus;
        private final JLabel baseValue;
        private final JLabel driverValue;
        private final JLabel addonsValue;
        private final JLabel discountValue;
        private final JLabel totalValue;
        private PromoCode appliedPromo;

        private BookingDialog(Vehicle vehicle) {
            super(SwingUtilities.getWindowAncestor(AvailableVehiclesPanel.this),
                    "SMART BOOKING", Dialog.ModalityType.APPLICATION_MODAL);
            this.vehicle = vehicle;
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            setMinimumSize(new Dimension(560, 620));

            LocalDate today = LocalDate.now();
            Date todayDate = toDate(today);
            startDateSpinner = new JSpinner(new SpinnerDateModel(
                    todayDate, todayDate, null, Calendar.DAY_OF_MONTH));
            JSpinner.DateEditor dateEditor =
                    new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd");
            startDateSpinner.setEditor(dateEditor);
            JTextField dateField = dateEditor.getTextField();
            UITheme.styleField(dateField);

            durationSpinner = new JSpinner(
                    new SpinnerNumberModel(1, 1, 90, 1));
            durationSpinner.setFont(UITheme.FONT_BODY);

            endDateValue = themedValueLabel();
            dateStatus = new JLabel();
            dateStatus.setFont(UITheme.FONT_SMALL);

            selfDriveButton = new JRadioButton("Self-Drive (৳0/day)", true);
            withDriverButton = new JRadioButton("With Driver (+৳800/day)");
            styleChoice(selfDriveButton);
            styleChoice(withDriverButton);
            ButtonGroup driverGroup = new ButtonGroup();
            driverGroup.add(selfDriveButton);
            driverGroup.add(withDriverButton);

            helmetAddon = new JCheckBox("Extra Helmet (+৳100)");
            babySeatAddon = new JCheckBox("Baby Seat (+৳300)");
            fuelAddon = new JCheckBox("Full Fuel Tank (+৳1500)");
            airportAddon = new JCheckBox("Airport Pickup (+৳500)");
            styleChoice(helmetAddon);
            styleChoice(babySeatAddon);
            styleChoice(fuelAddon);
            styleChoice(airportAddon);

            promoField = new CyberTextField(16);
            UITheme.styleField(promoField);
            JButton applyPromoButton = UITheme.secondaryButton("APPLY");
            promoStatus = new JLabel("Enter a code and apply to validate it.");
            promoStatus.setFont(UITheme.FONT_SMALL);

            baseValue = themedValueLabel();
            driverValue = themedValueLabel();
            addonsValue = themedValueLabel();
            discountValue = themedValueLabel();
            totalValue = themedValueLabel();
            totalValue.setFont(UITheme.FONT_H2);
            totalValue.setForeground(UITheme.CYAN);

            setContentPane(buildDialogContent(applyPromoButton));
            startDateSpinner.addChangeListener(event -> refreshEstimate());
            durationSpinner.addChangeListener(event -> refreshEstimate());
            selfDriveButton.addActionListener(event -> refreshEstimate());
            withDriverButton.addActionListener(event -> refreshEstimate());
            ActionListener addonListener = event -> refreshEstimate();
            helmetAddon.addActionListener(addonListener);
            babySeatAddon.addActionListener(addonListener);
            fuelAddon.addActionListener(addonListener);
            airportAddon.addActionListener(addonListener);
            applyPromoButton.addActionListener(event -> applyPromo());
            promoField.addActionListener(event -> applyPromo());
            promoField.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent event) {
                    promoInputChanged();
                }

                @Override
                public void removeUpdate(DocumentEvent event) {
                    promoInputChanged();
                }

                @Override
                public void changedUpdate(DocumentEvent event) {
                    promoInputChanged();
                }
            });

            refreshEstimate();
            pack();
            setSize(Math.max(getWidth(), 600), Math.min(
                    Math.max(getHeight(), 650), 720));
            setLocationRelativeTo(AvailableVehiclesPanel.this);
        }

        private JPanel buildDialogContent(JButton applyPromoButton) {
            JPanel root = new JPanel(new BorderLayout(12, 12));
            root.setBackground(UITheme.BACKGROUND);
            root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

            JPanel header = new CyberCard(new BorderLayout(6, 4));
            JLabel vehicleTitle = new JLabel(vehicle.getBrand() + " "
                    + vehicle.getModel());
            vehicleTitle.setFont(UITheme.FONT_H2);
            vehicleTitle.setForeground(UITheme.CYAN);
            JLabel vehicleMeta = new JLabel(vehicle.getCategory() + "  //  "
                    + vehicle.getVehicleId() + "  //  ৳"
                    + formatMoney(vehicle.getDailyRate()) + " per day");
            vehicleMeta.setFont(UITheme.FONT_BODY);
            vehicleMeta.setForeground(UITheme.TEXT);
            header.add(vehicleTitle, BorderLayout.NORTH);
            header.add(vehicleMeta, BorderLayout.CENTER);

            JPanel form = new JPanel(new GridBagLayout());
            form.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 4, 6, 4);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 0;
            gbc.gridx = 0;
            gbc.gridy = 0;
            form.add(createFormLabel("Start Date"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(startDateSpinner, gbc);

            gbc.gridx = 0;
            gbc.gridy++;
            gbc.weightx = 0;
            form.add(createFormLabel("Duration (Days)"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(durationSpinner, gbc);

            gbc.gridx = 0;
            gbc.gridy++;
            gbc.weightx = 0;
            form.add(createFormLabel("End Date"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(endDateValue, gbc);

            gbc.gridx = 1;
            gbc.gridy++;
            form.add(dateStatus, gbc);

            JPanel driverChoices = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 0));
            driverChoices.setOpaque(false);
            driverChoices.add(selfDriveButton);
            driverChoices.add(withDriverButton);
            gbc.gridx = 0;
            gbc.gridy++;
            gbc.gridwidth = 2;
            form.add(createFormLabel("Driver Option"), gbc);
            gbc.gridy++;
            form.add(driverChoices, gbc);

            JPanel addons = new JPanel(new GridBagLayout());
            addons.setOpaque(false);
            GridBagConstraints addonGbc = new GridBagConstraints();
            addonGbc.anchor = GridBagConstraints.WEST;
            addonGbc.fill = GridBagConstraints.HORIZONTAL;
            addonGbc.weightx = 1;
            addonGbc.gridx = 0;
            addonGbc.gridy = 0;
            addons.add(helmetAddon, addonGbc);
            addonGbc.gridx = 1;
            addons.add(babySeatAddon, addonGbc);
            addonGbc.gridx = 0;
            addonGbc.gridy = 1;
            addons.add(fuelAddon, addonGbc);
            addonGbc.gridx = 1;
            addons.add(airportAddon, addonGbc);
            gbc.gridy++;
            form.add(createFormLabel("Optional Add-ons"), gbc);
            gbc.gridy++;
            form.add(addons, gbc);

            JPanel promoRow = new JPanel(new BorderLayout(8, 0));
            promoRow.setOpaque(false);
            promoRow.add(promoField, BorderLayout.CENTER);
            promoRow.add(applyPromoButton, BorderLayout.EAST);
            gbc.gridy++;
            form.add(createFormLabel("Promo Code"), gbc);
            gbc.gridy++;
            form.add(promoRow, gbc);
            gbc.gridy++;
            promoStatus.setForeground(UITheme.MUTED);
            form.add(promoStatus, gbc);

            JPanel costCard = createCostCard();
            gbc.gridy++;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            form.add(costCard, gbc);

            JScrollPane scrollPane = new JScrollPane(form);
            UITheme.styleScrollPane(scrollPane);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setOpaque(false);
            root.add(header, BorderLayout.NORTH);
            root.add(scrollPane, BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            JButton cancelButton = UITheme.secondaryButton("CANCEL");
            JButton confirmButton = UITheme.successButton("CONFIRM BOOKING");
            cancelButton.addActionListener(event -> dispose());
            confirmButton.addActionListener(event -> confirmBooking());
            actions.add(cancelButton);
            actions.add(confirmButton);
            root.add(actions, BorderLayout.SOUTH);
            return root;
        }

        private JPanel createCostCard() {
            JPanel card = new CyberCard(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 4, 4, 4);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1;
            card.add(createFormLabel("LIVE COST BREAKDOWN"), gbc);
            addCostRow(card, gbc, 1, "Base Rental", baseValue);
            addCostRow(card, gbc, 2, "Driver Fee", driverValue);
            addCostRow(card, gbc, 3, "Add-ons Total", addonsValue);
            addCostRow(card, gbc, 4, "Promo Discount", discountValue);
            addCostRow(card, gbc, 5, "Grand Total", totalValue);
            return card;
        }

        private void addCostRow(JPanel card, GridBagConstraints original,
                                int row, String label, JLabel value) {
            GridBagConstraints gbc = (GridBagConstraints) original.clone();
            gbc.gridy = row;
            gbc.gridx = 0;
            gbc.weightx = 1;
            card.add(createFormLabel(label), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0;
            gbc.anchor = GridBagConstraints.EAST;
            card.add(value, gbc);
        }

        private void applyPromo() {
            String code = promoField.getText().trim();
            PromoCode promo = promoManager.findByCode(code);
            if (promo != null && promoManager.validatePromo(code)) {
                appliedPromo = promo;
                promoStatus.setText("Applied: "
                        + promo.getDiscountPercent() + "% OFF");
                promoStatus.setForeground(UITheme.SUCCESS);
            } else {
                appliedPromo = null;
                promoStatus.setText("Invalid or expired code");
                promoStatus.setForeground(UITheme.DANGER);
            }
            refreshEstimate();
        }

        private void promoInputChanged() {
            if (appliedPromo != null
                    && !appliedPromo.getCode().equalsIgnoreCase(
                            promoField.getText().trim())) {
                appliedPromo = null;
                promoStatus.setText("Apply the edited code to validate it.");
                promoStatus.setForeground(UITheme.MUTED);
                refreshEstimate();
            }
        }

        private void refreshEstimate() {
            LocalDate startDate = selectedStartDate();
            int days = (Integer) durationSpinner.getValue();
            LocalDate endDate = startDate.plusDays(days);
            endDateValue.setText(endDate.toString());

            boolean conflict = rentalManager.hasDateConflict(
                    vehicle.getVehicleId(), startDate, endDate);
            dateStatus.setText(conflict
                    ? "These dates overlap an active booking."
                    : "No active booking conflict for these dates.");
            dateStatus.setForeground(conflict
                    ? UITheme.DANGER : UITheme.SUCCESS);

            double base = days * vehicle.getDailyRate();
            double driver = withDriverButton.isSelected() ? days * 800d : 0d;
            double addons = selectedAddonsTotal();
            double subtotal = base + driver + addons;
            int discountPercent = appliedDiscountPercent();
            double discount = subtotal * discountPercent / 100d;
            double total = roundCurrency(subtotal - discount);

            baseValue.setText("৳ " + formatMoney(base));
            driverValue.setText("৳ " + formatMoney(driver));
            addonsValue.setText("৳ " + formatMoney(addons));
            discountValue.setText("- ৳ " + formatMoney(discount));
            totalValue.setText("৳ " + formatMoney(total));
        }

        private LocalDate selectedStartDate() {
            return toLocalDate((Date) startDateSpinner.getValue());
        }

        private double selectedAddonsTotal() {
            double total = 0d;
            if (helmetAddon.isSelected()) {
                total += 100d;
            }
            if (babySeatAddon.isSelected()) {
                total += 300d;
            }
            if (fuelAddon.isSelected()) {
                total += 1500d;
            }
            if (airportAddon.isSelected()) {
                total += 500d;
            }
            return total;
        }

        private List<String> selectedAddons() {
            List<String> selected = new ArrayList<>();
            if (helmetAddon.isSelected()) {
                selected.add("Extra Helmet");
            }
            if (babySeatAddon.isSelected()) {
                selected.add("Baby Seat");
            }
            if (fuelAddon.isSelected()) {
                selected.add("Full Fuel Tank");
            }
            if (airportAddon.isSelected()) {
                selected.add("Airport Pickup");
            }
            return selected;
        }

        private void confirmBooking() {
            if (customer.isBlacklisted()) {
                ToastNotification.show(AvailableVehiclesPanel.this,
                        "This account is restricted from making new bookings.",
                        ToastNotification.ToastType.ERROR);
                dispose();
                return;
            }
            if (!vehicle.isAvailable()) {
                ToastNotification.show(AvailableVehiclesPanel.this,
                        "This vehicle is no longer available.",
                        ToastNotification.ToastType.WARNING);
                dispose();
                applyFilters();
                return;
            }

            LocalDate startDate = selectedStartDate();
            if (startDate.isBefore(LocalDate.now())) {
                dateStatus.setText("Start date cannot be in the past.");
                dateStatus.setForeground(UITheme.DANGER);
                return;
            }

            int days = (Integer) durationSpinner.getValue();
            LocalDate endDate = startDate.plusDays(days);
            if (rentalManager.hasDateConflict(
                    vehicle.getVehicleId(), startDate, endDate)) {
                dateStatus.setText("These dates overlap an active booking.");
                dateStatus.setForeground(UITheme.DANGER);
                return;
            }

            String rentalId = nextRentalId();
            Rental rental = rentalManager.bookVehicle(
                    rentalId, customer, vehicle, startDate, endDate);
            if (rental == null) {
                ToastNotification.show(AvailableVehiclesPanel.this,
                        "Booking could not be completed. Refresh and try again.",
                        ToastNotification.ToastType.ERROR);
                dispose();
                applyFilters();
                return;
            }

            rental.setWithDriver(withDriverButton.isSelected());
            List<String> addons = selectedAddons();
            rental.setAddons(addons.isEmpty()
                    ? "NONE" : String.join(", ", addons));
            rental.setPromoCode(appliedPromo != null
                    && promoManager.validatePromo(appliedPromo.getCode())
                    ? appliedPromo.getCode() : "NONE");
            rental.setFinalTotal(calculateFinalTotal(days));

            FileHandler.saveRentals(rentalManager);
            FileHandler.saveVehicles(vehicleManager);
            applyFilters();
            dispose();
            ToastNotification.show(AvailableVehiclesPanel.this,
                    "Booking successful. Rental ID: " + rentalId,
                    ToastNotification.ToastType.SUCCESS);

            try {
                java.nio.file.Path invoicePath =
                        InvoiceGenerator.generateHtmlInvoice(rental);
                int openInvoice = JOptionPane.showConfirmDialog(
                        AvailableVehiclesPanel.this,
                        "Booking is confirmed. Open the invoice in your browser "
                                + "to view, print, or save as PDF?",
                        "Booking Complete",
                        JOptionPane.YES_NO_OPTION);
                if (openInvoice == JOptionPane.YES_OPTION
                        && !InvoiceGenerator.openInvoiceInBrowser(invoicePath)) {
                    ToastNotification.show(AvailableVehiclesPanel.this,
                            "The invoice was created, but a browser could not be opened.",
                            ToastNotification.ToastType.WARNING);
                }
            } catch (IOException exception) {
                ToastNotification.show(AvailableVehiclesPanel.this,
                        "Booking was saved, but the invoice could not be created: "
                                + exception.getMessage(),
                        ToastNotification.ToastType.ERROR);
            }
        }

        private double calculateFinalTotal(int days) {
            double subtotal = days * vehicle.getDailyRate()
                    + (withDriverButton.isSelected() ? days * 800d : 0d)
                    + selectedAddonsTotal();
            int discountPercent = appliedDiscountPercent();
            return roundCurrency(subtotal - subtotal * discountPercent / 100d);
        }

        private int appliedDiscountPercent() {
            if (appliedPromo == null) {
                return 0;
            }
            if (!promoManager.validatePromo(appliedPromo.getCode())) {
                appliedPromo = null;
                promoStatus.setText("Invalid or expired code");
                promoStatus.setForeground(UITheme.DANGER);
                return 0;
            }
            return appliedPromo.getDiscountPercent();
        }

        private JLabel createFormLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(UITheme.FONT_SMALL);
            label.setForeground(UITheme.MUTED);
            return label;
        }

        private JLabel themedValueLabel() {
            JLabel label = new JLabel();
            label.setFont(UITheme.FONT_BODY);
            label.setForeground(UITheme.TEXT);
            return label;
        }

        private void styleChoice(JComponent component) {
            component.setOpaque(false);
            component.setForeground(UITheme.TEXT);
            component.setFont(UITheme.FONT_BODY);
        }

        private double roundCurrency(double amount) {
            return Math.round(amount * 100d) / 100d;
        }
    }
}
