package gui;

import manager.RentalManager;
import manager.VehicleManager;
import model.Bike;
import model.Car;
import model.Truck;
import model.Van;
import model.Vehicle;
import utility.FileHandler;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class VehiclePanel extends JPanel {

    private static final String[] CATEGORIES = {
        "Car", "Bike", "Truck", "Van"
    };

    private final VehicleManager vehicleManager;
    private final RentalManager rentalManager;

    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> categoryFilter;
    private JComboBox<String> sortBox;

    public VehiclePanel(VehicleManager vehicleManager) {
        this(vehicleManager, null);
    }

    public VehiclePanel(VehicleManager vehicleManager,
                        RentalManager rentalManager) {
        this.vehicleManager = vehicleManager;
        this.rentalManager = rentalManager;

        setLayout(new BorderLayout(16, 16));
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new javax.swing.BoxLayout(heading,
                javax.swing.BoxLayout.Y_AXIS));
        JLabel title = new JLabel("VEHICLE FLEET");
        title.setFont(UITheme.FONT_H1);
        title.setForeground(UITheme.CYAN);
        JLabel subtitle = new JLabel(
                "Manage vehicle details, maintenance, and fleet alerts");
        subtitle.setForeground(UITheme.MUTED);
        heading.add(title);
        heading.add(javax.swing.Box.createVerticalStrut(4));
        heading.add(subtitle);

        JPanel north = new JPanel(new BorderLayout(8, 12));
        north.setOpaque(false);
        north.add(heading, BorderLayout.NORTH);
        north.add(createFilterToolbar(), BorderLayout.SOUTH);

        String[] columns = {
            "Vehicle ID", "Category", "Brand", "Model", "Registration",
            "Daily Rate", "Status", "Fitness Expiry", "Rentals", "Alert"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        vehicleTable = new CyberTable(tableModel);
        vehicleTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        UITheme.styleTable(vehicleTable);
        vehicleTable.setDefaultRenderer(Object.class,
                new VehicleAlertRenderer());
        vehicleTable.getColumnModel().getColumn(6)
                .setCellRenderer(new StatusBadgeRenderer());
        setColumnWidths();

        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        UITheme.styleScrollPane(scrollPane);
        scrollPane.setPreferredSize(new Dimension(900, 420));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addButton = UITheme.primaryButton("ADD VEHICLE");
        JButton updateButton = UITheme.secondaryButton("UPDATE VEHICLE");
        JButton maintenanceButton =
                UITheme.secondaryButton("TOGGLE MAINTENANCE");
        JButton deleteButton = UITheme.dangerButton("DELETE VEHICLE");
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(maintenanceButton);
        actions.add(deleteButton);

        add(north, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        addButton.addActionListener(event -> addVehicle());
        updateButton.addActionListener(event -> updateVehicle());
        maintenanceButton.addActionListener(event -> toggleMaintenance());
        deleteButton.addActionListener(event -> deleteVehicle());

        refreshTable();
    }

    private JPanel createFilterToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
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

        toolbar.add(createLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(createLabel("Category:"));
        toolbar.add(categoryFilter);
        toolbar.add(createLabel("Sort By:"));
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

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SMALL);
        label.setForeground(UITheme.MUTED);
        return label;
    }

    private void setColumnWidths() {
        int[] widths = {85, 75, 110, 110, 115, 95, 90, 115, 70, 145};
        for (int index = 0; index < widths.length; index++) {
            vehicleTable.getColumnModel().getColumn(index)
                    .setPreferredWidth(widths[index]);
        }
    }

    private void refreshTable() {
        applyFilters();
    }

    private void applyFilters() {
        if (tableModel == null) {
            return;
        }
        String keyword = searchField.getText().trim().toLowerCase(Locale.ROOT);
        String category = String.valueOf(categoryFilter.getSelectedItem());
        String sort = String.valueOf(sortBox.getSelectedItem());
        List<Vehicle> vehicles = new ArrayList<>();

        for (Vehicle vehicle : vehicleManager.getAllVehicles()) {
            if (!"All".equals(category)
                    && !category.equalsIgnoreCase(vehicle.getCategory())) {
                continue;
            }
            if (!matchesSearch(vehicle, keyword)) {
                continue;
            }
            vehicles.add(vehicle);
        }

        if ("Price: Low to High".equals(sort)) {
            vehicles.sort(Comparator.comparingDouble(Vehicle::getDailyRate));
        } else if ("Price: High to Low".equals(sort)) {
            vehicles.sort(Comparator.comparingDouble(Vehicle::getDailyRate)
                    .reversed());
        }

        tableModel.setRowCount(0);
        for (Vehicle vehicle : vehicles) {
            tableModel.addRow(vehicleRow(vehicle));
        }
        vehicleTable.repaint();
    }

    private boolean matchesSearch(Vehicle vehicle, String keyword) {
        return keyword.isEmpty()
                || contains(vehicle.getVehicleId(), keyword)
                || contains(vehicle.getBrand(), keyword)
                || contains(vehicle.getModel(), keyword)
                || contains(vehicle.getRegistrationNumber(), keyword);
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private Object[] vehicleRow(Vehicle vehicle) {
        return new Object[]{
            vehicle.getVehicleId(),
            vehicle.getCategory(),
            vehicle.getBrand(),
            vehicle.getModel(),
            vehicle.getRegistrationNumber(),
            vehicle.getDailyRate(),
            vehicle.getStatus(),
            vehicle.getFitnessExpiryDate() == null
                    ? "—" : vehicle.getFitnessExpiryDate().toString(),
            vehicle.getTotalRentals(),
            alertText(vehicle)
        };
    }

    private String alertText(Vehicle vehicle) {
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
        return alerts.isEmpty() ? "OK" : String.join(", ", alerts);
    }

    private Vehicle selectedVehicle() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return vehicleManager.findVehicle(
                String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private void addVehicle() {
        VehicleForm form = new VehicleForm(null);
        int result = JOptionPane.showConfirmDialog(this, form.panel,
                "Add New Vehicle", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String id = form.idField.getText().trim();
            String brand = form.brandField.getText().trim();
            String model = form.modelField.getText().trim();
            String registration = form.registrationField.getText().trim();
            double rate = parseRate(form.rateField.getText());
            LocalDate expiry = parseExpiryDate(form.expiryField.getText());
            String category = String.valueOf(form.categoryBox.getSelectedItem());

            if (id.isEmpty() || brand.isEmpty() || model.isEmpty()
                    || registration.isEmpty() || !Double.isFinite(rate)
                    || rate <= 0) {
                ToastNotification.show(this,
                        "Enter a vehicle ID, details, and a positive daily rate.",
                        ToastNotification.ToastType.WARNING);
                return;
            }

            Vehicle vehicle = createVehicle(category, id, brand, model,
                    registration, rate, "Available", expiry, 0);
            if (!vehicleManager.addVehicle(vehicle)) {
                ToastNotification.show(this, "That vehicle ID already exists.",
                        ToastNotification.ToastType.WARNING);
                return;
            }

            if (!FileHandler.saveVehiclesWithResult(vehicleManager)) {
                refreshTable();
                ToastNotification.show(this,
                        "Vehicle was added in this session but could not be saved.",
                        ToastNotification.ToastType.ERROR);
                return;
            }
            refreshTable();
            ToastNotification.show(this, "Vehicle added successfully.",
                    ToastNotification.ToastType.SUCCESS);
        } catch (NumberFormatException exception) {
            ToastNotification.show(this, "Daily rate must be a valid number.",
                    ToastNotification.ToastType.WARNING);
        } catch (DateTimeParseException exception) {
            ToastNotification.show(this,
                    "Fitness expiry must use YYYY-MM-DD or be left blank.",
                    ToastNotification.ToastType.WARNING);
        }
    }

    private void updateVehicle() {
        Vehicle current = selectedVehicle();
        if (current == null) {
            ToastNotification.show(this, "Select a vehicle first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        VehicleForm form = new VehicleForm(current);
        if (rentalManager == null) {
            form.categoryBox.setEnabled(false);
        }
        int result = JOptionPane.showConfirmDialog(this, form.panel,
                "Update Vehicle", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String brand = form.brandField.getText().trim();
            String model = form.modelField.getText().trim();
            String registration = form.registrationField.getText().trim();
            double rate = parseRate(form.rateField.getText());
            LocalDate expiry = parseExpiryDate(form.expiryField.getText());
            String category = String.valueOf(form.categoryBox.getSelectedItem());

            if (brand.isEmpty() || model.isEmpty() || registration.isEmpty()
                    || !Double.isFinite(rate) || rate <= 0) {
                ToastNotification.show(this,
                        "Enter vehicle details and a positive daily rate.",
                        ToastNotification.ToastType.WARNING);
                return;
            }

            if (!category.equalsIgnoreCase(current.getCategory())) {
                if (current.getStatus().equalsIgnoreCase("Rented")) {
                    ToastNotification.show(this,
                            "A rented vehicle's category cannot be changed.",
                            ToastNotification.ToastType.WARNING);
                    return;
                }
                Vehicle replacement = createVehicle(category,
                        current.getVehicleId(), brand, model, registration,
                        rate, current.getStatus(), expiry,
                        current.getTotalRentals());
                if (!vehicleManager.replaceVehicle(
                        current.getVehicleId(), replacement)) {
                    ToastNotification.show(this,
                            "Vehicle category could not be updated.",
                            ToastNotification.ToastType.ERROR);
                    return;
                }
                rentalManager.replaceVehicleReferences(
                        current.getVehicleId(), replacement);
            } else {
                boolean updated = vehicleManager.updateVehicle(
                        current.getVehicleId(), brand, model, registration, rate);
                if (!updated) {
                    ToastNotification.show(this,
                            "Vehicle could not be updated.",
                            ToastNotification.ToastType.ERROR);
                    return;
                }
                current.setFitnessExpiryDate(expiry);
            }

            if (!FileHandler.saveVehiclesWithResult(vehicleManager)) {
                refreshTable();
                ToastNotification.show(this,
                        "Vehicle changes could not be saved.",
                        ToastNotification.ToastType.ERROR);
                return;
            }
            refreshTable();
            ToastNotification.show(this, "Vehicle updated successfully.",
                    ToastNotification.ToastType.SUCCESS);
        } catch (NumberFormatException exception) {
            ToastNotification.show(this, "Daily rate must be a valid number.",
                    ToastNotification.ToastType.WARNING);
        } catch (DateTimeParseException exception) {
            ToastNotification.show(this,
                    "Fitness expiry must use YYYY-MM-DD or be left blank.",
                    ToastNotification.ToastType.WARNING);
        }
    }

    private void toggleMaintenance() {
        Vehicle vehicle = selectedVehicle();
        if (vehicle == null) {
            ToastNotification.show(this, "Select a vehicle first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }
        if ("Rented".equalsIgnoreCase(vehicle.getStatus())) {
            ToastNotification.show(this,
                    "Maintenance cannot be toggled while the vehicle is rented.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        String oldStatus = vehicle.getStatus();
        vehicle.setStatus(vehicle.isUnderMaintenance()
                ? "Available" : "Maintenance");
        if (!FileHandler.saveVehiclesWithResult(vehicleManager)) {
            vehicle.setStatus(oldStatus);
            ToastNotification.show(this,
                    "Vehicle status could not be saved.",
                    ToastNotification.ToastType.ERROR);
            return;
        }
        refreshTable();
        ToastNotification.show(this,
                vehicle.isUnderMaintenance()
                        ? "Vehicle placed in maintenance."
                        : "Vehicle marked available.",
                ToastNotification.ToastType.SUCCESS);
    }

    private void deleteVehicle() {
        Vehicle vehicle = selectedVehicle();
        if (vehicle == null) {
            ToastNotification.show(this, "Select a vehicle first.",
                    ToastNotification.ToastType.WARNING);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete vehicle " + vehicle.getVehicleId() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (vehicleManager.deleteVehicle(vehicle.getVehicleId())) {
            if (!FileHandler.saveVehiclesWithResult(vehicleManager)) {
                vehicleManager.addVehicle(vehicle);
                refreshTable();
                ToastNotification.show(this,
                        "Vehicle deletion could not be saved.",
                        ToastNotification.ToastType.ERROR);
                return;
            }
            refreshTable();
            ToastNotification.show(this, "Vehicle deleted successfully.",
                    ToastNotification.ToastType.SUCCESS);
        } else {
            ToastNotification.show(this,
                    "This vehicle cannot be deleted while rented.",
                    ToastNotification.ToastType.ERROR);
        }
    }

    private double parseRate(String value) {
        return Double.parseDouble(value.trim());
    }

    private LocalDate parseExpiryDate(String value) {
        String date = value.trim();
        return date.isEmpty() ? null : LocalDate.parse(date);
    }

    private Vehicle createVehicle(String category, String id, String brand,
                                  String model, String registration,
                                  double rate, String status,
                                  LocalDate expiry, int rentals) {
        switch (category) {
            case "Car":
                return new Car(id, brand, model, registration, rate,
                        status, expiry, rentals);
            case "Bike":
                return new Bike(id, brand, model, registration, rate,
                        status, expiry, rentals);
            case "Truck":
                return new Truck(id, brand, model, registration, rate,
                        status, expiry, rentals);
            case "Van":
                return new Van(id, brand, model, registration, rate,
                        status, expiry, rentals);
            default:
                throw new IllegalArgumentException(
                        "Unsupported vehicle category: " + category);
        }
    }

    private final class VehicleForm {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private final JTextField idField = new CyberTextField();
        private final JComboBox<String> categoryBox =
                new JComboBox<>(CATEGORIES);
        private final JTextField brandField = new CyberTextField();
        private final JTextField modelField = new CyberTextField();
        private final JTextField registrationField = new CyberTextField();
        private final JTextField rateField = new CyberTextField();
        private final JTextField expiryField = new CyberTextField();

        private VehicleForm(Vehicle vehicle) {
            panel.setBackground(UITheme.SURFACE);
            UITheme.styleComboBox(categoryBox);
            UITheme.styleField(idField);
            UITheme.styleField(brandField);
            UITheme.styleField(modelField);
            UITheme.styleField(registrationField);
            UITheme.styleField(rateField);
            UITheme.styleField(expiryField);
            idField.setEditable(vehicle == null);

            if (vehicle != null) {
                idField.setText(vehicle.getVehicleId());
                categoryBox.setSelectedItem(vehicle.getCategory());
                brandField.setText(vehicle.getBrand());
                modelField.setText(vehicle.getModel());
                registrationField.setText(vehicle.getRegistrationNumber());
                rateField.setText(Double.toString(vehicle.getDailyRate()));
                expiryField.setText(vehicle.getFitnessExpiryDate() == null
                        ? "" : vehicle.getFitnessExpiryDate().toString());
            }

            addFormRow(0, "Vehicle ID:", idField);
            addFormRow(1, "Category:", categoryBox);
            addFormRow(2, "Brand:", brandField);
            addFormRow(3, "Model:", modelField);
            addFormRow(4, "Registration Number:", registrationField);
            addFormRow(5, "Daily Rate:", rateField);
            addFormRow(6, "Fitness Expiry (YYYY-MM-DD):", expiryField);
        }

        private void addFormRow(int row, String labelText,
                                JComponent component) {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6, 8, 6, 8);
            gbc.gridy = row;
            gbc.gridx = 0;
            gbc.weightx = 0;
            gbc.anchor = GridBagConstraints.WEST;
            panel.add(new JLabel(labelText), gbc);
            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(component, gbc);
        }
    }

    private final class VehicleAlertRenderer extends DefaultTableCellRenderer {
        private final Color alertBackground = new Color(51, 37, 28);

        private VehicleAlertRenderer() {
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table,
                Object value, boolean selected, boolean focused,
                int row, int column) {
            super.getTableCellRendererComponent(table, value, selected,
                    focused, row, column);
            if (selected) {
                setBackground(table.getSelectionBackground());
                setForeground(table.getSelectionForeground());
                return this;
            }

            int modelRow = table.convertRowIndexToModel(row);
            String vehicleId = String.valueOf(
                    tableModel.getValueAt(modelRow, 0));
            Vehicle vehicle = vehicleManager.findVehicle(vehicleId);
            boolean alert = vehicle != null
                    && (vehicle.isFitnessExpiringSoon()
                            || vehicle.isServiceDue()
                            || vehicle.isUnderMaintenance());
            setBackground(alert ? alertBackground
                    : (row % 2 == 0 ? UITheme.NAVY : UITheme.ROW_ALT));
            if (column == 9 && alert) {
                setForeground(UITheme.WARNING);
                setFont(UITheme.FONT_BUTTON);
            } else {
                setForeground(UITheme.TEXT);
                setFont(UITheme.FONT_BODY);
            }
            return this;
        }
    }
}
