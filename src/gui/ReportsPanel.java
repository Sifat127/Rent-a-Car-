package gui;

import manager.CustomerManager;
import manager.PromoManager;
import manager.RentalManager;
import manager.VehicleManager;
import model.PromoCode;
import model.Rental;
import model.Vehicle;
import utility.CsvExporter;
import utility.FileHandler;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReportsPanel extends JPanel {

    private final VehicleManager vehicleManager;
    private final CustomerManager customerManager;
    private final RentalManager rentalManager;
    private final PromoManager promoManager;
    private final JLabel[] metricLabels = new JLabel[7];
    private final long[] metricTargets = new long[7];
    private final Timer countTimer;
    private final DefaultTableModel alertModel;
    private final DefaultTableModel promoModel;
    private final JTable alertTable;
    private final JTable promoTable;
    private final JLabel fleetTitle;
    private final JTextField promoCodeField;
    private final JTextField promoDiscountField;
    private final JTextField promoExpiryField;
    private long animationStart;

    public ReportsPanel(VehicleManager vehicleManager,
                        CustomerManager customerManager,
                        RentalManager rentalManager) {
        this(vehicleManager, customerManager, rentalManager, new PromoManager());
    }

    public ReportsPanel(VehicleManager vehicleManager,
                        CustomerManager customerManager,
                        RentalManager rentalManager,
                        PromoManager promoManager) {
        this.vehicleManager = vehicleManager;
        this.customerManager = customerManager;
        this.rentalManager = rentalManager;
        this.promoManager = promoManager == null
                ? new PromoManager() : promoManager;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel heading = new JPanel(new BorderLayout(8, 8));
        heading.setOpaque(false);
        heading.add(UITheme.sectionHeading("SYSTEM // OVERVIEW",
                "Live operations, fleet alerts, promotions, and revenue"),
                BorderLayout.CENTER);
        JButton refreshButton = UITheme.primaryButton("REFRESH REPORTS");
        JButton exportButton = UITheme.secondaryButton("EXPORT REPORT CSV");
        JPanel headingActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headingActions.setOpaque(false);
        headingActions.add(exportButton);
        headingActions.add(refreshButton);
        heading.add(headingActions, BorderLayout.EAST);

        JPanel reportPanel = new JPanel(new GridLayout(2, 4, 12, 12));
        reportPanel.setOpaque(false);
        String[] names = {
            "Total Vehicles", "Available Vehicles", "Rented Vehicles",
            "Total Customers", "Active Rentals", "Completed Rentals",
            "Total Revenue"
        };
        Color[] accents = {
            UITheme.CYAN, UITheme.SUCCESS, UITheme.DANGER, UITheme.VIOLET,
            UITheme.DANGER, UITheme.CYAN, UITheme.WARNING
        };
        for (int i = 0; i < metricLabels.length; i++) {
            metricLabels[i] = new JLabel("0");
            metricLabels[i].setFont(i == 6
                    ? UITheme.FONT_H2 : UITheme.FONT_KPI);
            metricLabels[i].setForeground(accents[i]);
            reportPanel.add(createCard(names[i], metricLabels[i]));
        }

        alertModel = readOnlyModel(new String[]{
            "Vehicle ID", "Vehicle", "Status", "Alerts"
        });
        alertTable = new CyberTable(alertModel);
        UITheme.styleTable(alertTable);
        JScrollPane alertScroll = new JScrollPane(alertTable);
        UITheme.styleScrollPane(alertScroll);
        alertScroll.setPreferredSize(new java.awt.Dimension(420, 190));

        JPanel fleetPanel = new JPanel(new BorderLayout(8, 8));
        fleetPanel.setOpaque(false);
        fleetTitle = new JLabel("FLEET ALERTS (0)");
        fleetTitle.setFont(UITheme.FONT_BUTTON);
        fleetTitle.setForeground(UITheme.CYAN);
        fleetPanel.add(fleetTitle, BorderLayout.NORTH);
        fleetPanel.add(alertScroll, BorderLayout.CENTER);

        promoModel = readOnlyModel(new String[]{
            "Code", "Discount %", "Expiry Date", "Status"
        });
        promoTable = new CyberTable(promoModel);
        UITheme.styleTable(promoTable);
        JScrollPane promoScroll = new JScrollPane(promoTable);
        UITheme.styleScrollPane(promoScroll);
        promoScroll.setPreferredSize(new java.awt.Dimension(520, 190));

        JPanel promoPanel = new JPanel(new BorderLayout(8, 8));
        promoPanel.setOpaque(false);
        JLabel promoTitle = new JLabel("PROMO CODE MANAGEMENT");
        promoTitle.setFont(UITheme.FONT_BUTTON);
        promoTitle.setForeground(UITheme.CYAN);
        promoPanel.add(promoTitle, BorderLayout.NORTH);
        promoPanel.add(promoScroll, BorderLayout.CENTER);

        promoCodeField = new CyberTextField(10);
        promoDiscountField = new CyberTextField(5);
        promoExpiryField = new CyberTextField(10);
        UITheme.styleField(promoCodeField);
        UITheme.styleField(promoDiscountField);
        UITheme.styleField(promoExpiryField);
        promoCodeField.setToolTipText("Code");
        promoDiscountField.setToolTipText("Discount %");
        promoExpiryField.setToolTipText("Expiry YYYY-MM-DD");
        JPanel promoActions = new JPanel(new GridLayout(3, 1, 4, 4));
        promoActions.setOpaque(false);
        JPanel codeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        codeRow.setOpaque(false);
        codeRow.add(new JLabel("Code"));
        codeRow.add(promoCodeField);
        JPanel discountRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0));
        discountRow.setOpaque(false);
        discountRow.add(new JLabel("Discount %"));
        discountRow.add(promoDiscountField);
        discountRow.add(new JLabel("Expiry"));
        discountRow.add(promoExpiryField);
        JPanel promoButtonRow = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0));
        promoButtonRow.setOpaque(false);
        JButton addPromoButton = UITheme.primaryButton("ADD PROMO");
        JButton togglePromoButton = UITheme.secondaryButton("TOGGLE ACTIVE");
        promoButtonRow.add(addPromoButton);
        promoButtonRow.add(togglePromoButton);
        promoActions.add(codeRow);
        promoActions.add(discountRow);
        promoActions.add(promoButtonRow);
        promoPanel.add(promoActions, BorderLayout.SOUTH);

        JPanel operations = new JPanel(new GridLayout(1, 2, 16, 0));
        operations.setOpaque(false);
        operations.add(fleetPanel);
        operations.add(promoPanel);

        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setOpaque(false);
        content.add(reportPanel, BorderLayout.NORTH);
        content.add(operations, BorderLayout.CENTER);
        JScrollPane contentScroll = new JScrollPane(content);
        contentScroll.setBorder(null);
        contentScroll.setOpaque(false);
        contentScroll.getViewport().setOpaque(false);
        contentScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(heading, BorderLayout.NORTH);
        add(contentScroll, BorderLayout.CENTER);

        countTimer = new Timer(16, event -> updateCountAnimation());
        refreshButton.addActionListener(event -> refreshReports());
        exportButton.addActionListener(event -> exportSummary());
        addPromoButton.addActionListener(event -> addPromo());
        togglePromoButton.addActionListener(event -> togglePromo());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent event) {
                refreshReports();
                animateTargets();
            }

            @Override
            public void componentHidden(ComponentEvent event) {
                countTimer.stop();
            }
        });
        refreshReports();
    }

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel createCard(String title, JLabel valueLabel) {
        CyberCard card = new CyberCard(new BorderLayout(8, 8));
        JLabel titleLabel = new JLabel("// " + title.toUpperCase(Locale.ROOT));
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.MUTED);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void refreshReports() {
        List<Vehicle> vehicles = vehicleManager.getAllVehicles();
        int available = 0;
        int rented = 0;
        for (Vehicle vehicle : vehicles) {
            if (vehicle.isAvailable()) {
                available++;
            } else if ("Rented".equalsIgnoreCase(vehicle.getStatus())) {
                rented++;
            }
        }
        int totalCustomers = customerManager.getAllCustomers().size();
        int active = rentalManager.getActiveRentals().size();
        List<Rental> completedRentals = rentalManager.getCompletedRentals();
        double revenue = 0;
        for (Rental rental : completedRentals) {
            revenue += rental.getFinalTotal();
        }

        metricTargets[0] = vehicles.size();
        metricTargets[1] = available;
        metricTargets[2] = rented;
        metricTargets[3] = totalCustomers;
        metricTargets[4] = active;
        metricTargets[5] = completedRentals.size();
        metricTargets[6] = Math.round(revenue * 100);
        refreshFleetAlerts(vehicles);
        fleetTitle.setText("FLEET ALERTS (" + alertModel.getRowCount() + ")");
        refreshPromos();
        if (isShowing()) {
            animateTargets();
        } else {
            renderTargets();
        }
    }

    private void refreshFleetAlerts(List<Vehicle> vehicles) {
        alertModel.setRowCount(0);
        for (Vehicle vehicle : vehicles) {
            List<String> alerts = new ArrayList<>();
            if (vehicle.isUnderMaintenance()) {
                alerts.add("Maintenance");
            }
            if (vehicle.isFitnessExpiringSoon()) {
                alerts.add("Fitness Expiring");
            }
            if (vehicle.isServiceDue()) {
                alerts.add("Service Due");
            }
            if (!alerts.isEmpty()) {
                alertModel.addRow(new Object[]{
                    vehicle.getVehicleId(),
                    vehicle.getBrand() + " " + vehicle.getModel(),
                    vehicle.getStatus(),
                    String.join(", ", alerts)
                });
            }
        }
    }

    private void refreshPromos() {
        promoModel.setRowCount(0);
        for (PromoCode promo : promoManager.getAllPromos()) {
            String status = promo.isExpired() ? "Expired"
                    : promo.isActive() ? "Active" : "Inactive";
            promoModel.addRow(new Object[]{
                promo.getCode(), promo.getDiscountPercent() + "%",
                promo.getExpiryDate() == null
                        ? "No expiry" : promo.getExpiryDate().toString(),
                status
            });
        }
    }

    private void addPromo() {
        String code = promoCodeField.getText().trim().toUpperCase(Locale.ROOT);
        String discountText = promoDiscountField.getText().trim();
        String expiryText = promoExpiryField.getText().trim();
        if (code.isEmpty()) {
            showPromoError("Enter a promo code.");
            return;
        }
        if (promoManager.findByCode(code) != null) {
            showPromoError("That promo code already exists.");
            return;
        }

        final int discount;
        try {
            discount = Integer.parseInt(discountText);
        } catch (NumberFormatException exception) {
            showPromoError("Discount must be a whole number from 1 to 90.");
            return;
        }
        if (discount < 1 || discount > 90) {
            showPromoError("Discount must be from 1 to 90 percent.");
            return;
        }

        final LocalDate expiryDate;
        try {
            expiryDate = LocalDate.parse(expiryText);
        } catch (DateTimeParseException exception) {
            showPromoError("Expiry must be a valid YYYY-MM-DD date.");
            return;
        }

        PromoCode promo = new PromoCode(code, discount, expiryDate, true);
        if (!promoManager.addPromo(promo)) {
            showPromoError("Promo code could not be added.");
            return;
        }
        if (!FileHandler.savePromosWithResult(promoManager.getAllPromos())) {
            refreshPromos();
            ToastNotification.show(this,
                    "Promo was added in this session but could not be saved.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        promoCodeField.setText("");
        promoDiscountField.setText("");
        promoExpiryField.setText("");
        refreshPromos();
        ToastNotification.show(this, "Promo code " + code + " created.",
                ToastNotification.ToastType.SUCCESS);
    }

    private void togglePromo() {
        int row = promoTable.getSelectedRow();
        if (row < 0) {
            ToastNotification.show(this, "Select a promo code first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }
        String code = String.valueOf(promoModel.getValueAt(row, 0));
        if (!promoManager.toggleActive(code)) {
            ToastNotification.show(this, "Promo code could not be updated.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        if (!FileHandler.savePromosWithResult(promoManager.getAllPromos())) {
            promoManager.toggleActive(code);
            refreshPromos();
            ToastNotification.show(this,
                    "Promo status could not be saved.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        refreshPromos();
        ToastNotification.show(this, "Promo code status updated.",
                ToastNotification.ToastType.SUCCESS);
    }

    private void showPromoError(String message) {
        ToastNotification.show(this, message,
                ToastNotification.ToastType.WARNING);
    }

    private void exportSummary() {
        java.nio.file.Path target = CsvExporter.showExportDialog(
                this, "rental-report.csv");
        if (target == null) {
            return;
        }
        try {
            CsvExporter.exportReportSummary(vehicleManager.getAllVehicles(),
                    customerManager.getAllCustomers(),
                    rentalManager.getAllRentals(), target);
            ToastNotification.show(this, "Report CSV exported successfully.",
                    ToastNotification.ToastType.SUCCESS);
        } catch (java.io.IOException exception) {
            ToastNotification.show(this,
                    "Report CSV export failed: " + exception.getMessage(),
                    ToastNotification.ToastType.ERROR);
        }
    }

    private void animateTargets() {
        if (!isShowing()) {
            return;
        }
        countTimer.stop();
        animationStart = System.nanoTime();
        for (JLabel label : metricLabels) {
            label.setText("0");
        }
        countTimer.start();
    }

    private void updateCountAnimation() {
        double progress = Math.min(1d,
                (System.nanoTime() - animationStart) / 400_000_000d);
        double eased = 1d - Math.pow(1d - progress, 3d);
        DecimalFormat format = new DecimalFormat("#,##0.00");
        for (int i = 0; i < metricLabels.length; i++) {
            long value = Math.round(metricTargets[i] * eased);
            metricLabels[i].setText(i == 6
                    ? "৳ " + format.format(value / 100d)
                    : String.format("%,d", value));
        }
        if (progress >= 1d) {
            renderTargets();
            countTimer.stop();
        }
    }

    private void renderTargets() {
        DecimalFormat format = new DecimalFormat("#,##0.00");
        for (int i = 0; i < metricLabels.length; i++) {
            metricLabels[i].setText(i == 6
                    ? "৳ " + format.format(metricTargets[i] / 100d)
                    : String.format("%,d", metricTargets[i]));
        }
    }

    @Override
    public void removeNotify() {
        countTimer.stop();
        super.removeNotify();
    }
}
