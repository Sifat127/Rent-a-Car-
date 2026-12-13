package utility;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

public class BackupThread extends Thread {

    @Override
    public void run() {

        while (true) {

            try {
                // Create backup directory
                Files.createDirectories(Paths.get("data/backups"));

                // Generate backup folder name
                String timestamp = java.time.LocalDateTime.now()
                        .toString().replace(":", "-");

                String backupFolder = "data/backups/" + timestamp;

                Files.createDirectories(Paths.get(backupFolder));

                // Files to back up
                String[] files = {
                    "data/vehicles.txt",
                    "data/customers.txt",
                    "data/rentals.txt",
                    "data/promos.txt"
                };

                for (String filePath : files) {

                    File file = new File(filePath);

                    if (file.exists()) {

                        Path destination = Paths.get(
                                backupFolder,
                                file.getName()
                        );

                        Files.copy(file.toPath(), destination,
                                StandardCopyOption.REPLACE_EXISTING);
                    }
                }

                System.out.println("Automatic backup completed.");

                // Wait 5 minutes
                Thread.sleep(5 * 60 * 1000);

            } catch (IOException | InterruptedException e) {

                System.out.println("Backup error: " + e.getMessage());

                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }
}