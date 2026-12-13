import model.*;
import manager.*;
import utility.FileHandler;
import utility.BackupThread;
import gui.LoginFrame;
import gui.UITheme;

public class Main {

    public static void main(String[] args) {
        UITheme.setup();

        // Create managers
        VehicleManager vehicleManager = new VehicleManager();
        CustomerManager customerManager = new CustomerManager();
        RentalManager rentalManager = new RentalManager();
        PromoManager promoManager = new PromoManager();

        // Load saved data
        FileHandler.loadVehicles(vehicleManager);
        FileHandler.loadCustomers(customerManager);
        FileHandler.loadPromos(promoManager);

        FileHandler.loadRentals(
                rentalManager,
                customerManager,
                vehicleManager
        );
        FileHandler.reconcileVehicleStatuses(vehicleManager, rentalManager);

        // Configure the administrator password outside source control.
        String adminPassword = System.getenv("RENTWHEELS_ADMIN_PASSWORD");
        if (adminPassword == null) {
            adminPassword = "";
        }
        Admin admin = new Admin(
                "A001",
                "Administrator",
                "admin",
                adminPassword,
                ""
        );

        BackupThread backupThread = new BackupThread();
        backupThread.setDaemon(true);
        backupThread.start();

        // Open login window
        new LoginFrame(
            customerManager,
            vehicleManager,
            rentalManager,
            admin,
            promoManager
        );
    }
}