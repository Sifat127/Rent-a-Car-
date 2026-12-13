package utility;

import gui.UITheme;
import model.Customer;
import model.Rental;
import model.Vehicle;

import java.awt.Desktop;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class InvoiceGenerator {

    private static final Path BILL_FOLDER = Paths.get("data", "bills");
    private static final double DRIVER_FEE_PER_DAY = 800d;

    private InvoiceGenerator() {
    }

    public static Path generateHtmlInvoice(Rental rental) throws IOException {
        Objects.requireNonNull(rental, "rental");
        Customer customer = Objects.requireNonNull(
                rental.getCustomer(), "rental customer");
        Vehicle vehicle = Objects.requireNonNull(
                rental.getVehicle(), "rental vehicle");

        Files.createDirectories(BILL_FOLDER);
        String rentalId = safeFileName(rental.getRentalId());
        Path invoicePath = BILL_FOLDER.resolve(rentalId + "_invoice.html");
        String html = createInvoiceHtml(rental, customer, vehicle);
        writeAtomically(invoicePath, html);
        return invoicePath;
    }

    public static boolean openInvoiceInBrowser(Path invoicePath) {
        if (invoicePath == null || GraphicsEnvironment.isHeadless()) {
            return false;
        }

        try {
            if (!Desktop.isDesktopSupported()) {
                return false;
            }
            Desktop desktop = Desktop.getDesktop();
            if (!desktop.isSupported(Desktop.Action.BROWSE)
                    || !Files.isRegularFile(invoicePath)) {
                return false;
            }
            desktop.browse(invoicePath.toAbsolutePath().toUri());
            return true;
        } catch (IOException | UnsupportedOperationException
                 | SecurityException exception) {
            return false;
        }
    }

    private static String createInvoiceHtml(Rental rental, Customer customer,
                                            Vehicle vehicle) {
        String status = valueOrDefault(rental.getStatus(), "UNKNOWN");
        String statusClass = "COMPLETED".equalsIgnoreCase(status)
                ? "completed" : "active";
        double baseRental = rental.getRentalDays() * vehicle.getDailyRate();
        double driverFee = rental.isWithDriver()
                ? rental.getRentalDays() * DRIVER_FEE_PER_DAY : 0d;

        StringBuilder html = new StringBuilder(5000);
        html.append("<!doctype html>\n<html lang=\"en\">\n<head>\n")
                .append("<meta charset=\"UTF-8\">\n")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
                .append("<title>RentWheels Invoice ")
                .append(escapeHtml(rental.getRentalId()))
                .append("</title>\n<style>\n")
                .append(styles())
                .append("\n</style>\n</head>\n<body>\n")
                .append("<main class=\"invoice\">\n")
                .append("<header class=\"top\">\n")
                .append("<div><div class=\"brand\">RentWheels</div>")
                .append("<div class=\"tagline\">RENTAL INVOICE</div></div>\n")
                .append("<div class=\"invoice-meta\"><div><span>INVOICE</span><strong>")
                .append(escapeHtml(rental.getRentalId()))
                .append("</strong></div><div><span>ISSUED</span><strong>")
                .append(escapeHtml(LocalDate.now().toString()))
                .append("</strong></div><div><span>STATUS</span><strong class=\"badge ")
                .append(statusClass).append("\">")
                .append(escapeHtml(status))
                .append("</strong></div></div>\n</header>\n")
                .append("<section class=\"details\">\n")
                .append("<div class=\"detail-card\"><h2>Customer</h2>")
                .append(detail("Customer ID", customer.getUserId()))
                .append(detail("Name", customer.getFullName()))
                .append(detail("Phone", customer.getPhone()))
                .append(detail("Loyalty Tier", customer.getLoyaltyTier()))
                .append("</div>\n")
                .append("<div class=\"detail-card\"><h2>Vehicle</h2>")
                .append(detail("Vehicle ID", vehicle.getVehicleId()))
                .append(detail("Category", vehicle.getCategory()))
                .append(detail("Vehicle", vehicle.getBrand() + " "
                        + vehicle.getModel()))
                .append(detail("Registration", vehicle.getRegistrationNumber()))
                .append(detail("Daily Rate", money(vehicle.getDailyRate())
                        + " BDT"))
                .append("</div>\n</section>\n")
                .append("<section class=\"rental-period\"><span>RENTAL PERIOD</span><strong>")
                .append(escapeHtml(rental.getRentalDate().toString()))
                .append(" &mdash; ")
                .append(escapeHtml(rental.getReturnDate().toString()))
                .append("</strong><span>")
                .append(rental.getRentalDays())
                .append(" day(s)</span></section>\n")
                .append("<section><h2>Cost Breakdown</h2>")
                .append("<table><thead><tr><th>Item</th><th>Details</th>")
                .append("<th class=\"amount\">Amount (BDT)</th></tr></thead><tbody>\n")
                .append(costRow("Base Rental",
                        rental.getRentalDays() + " days × "
                                + money(vehicle.getDailyRate()) + " / day",
                        money(baseRental)))
                .append(costRow("Driver Fee",
                        rental.isWithDriver()
                                ? rental.getRentalDays() + " days × "
                                        + money(DRIVER_FEE_PER_DAY) + " / day"
                                : "Self-drive",
                        money(driverFee)))
                .append(costRow("Add-ons", valueOrDefault(rental.getAddons(),
                        "NONE"), "—"))
                .append(costRow("Promo Code", valueOrDefault(
                        rental.getPromoCode(), "NONE"), "—"))
                .append(costRow("Inspection / Late / Damage Notes",
                        valueOrDefault(rental.getInspectionNotes(), "NONE"),
                        "—"))
                .append("</tbody><tfoot><tr><th colspan=\"2\">Grand Total</th>")
                .append("<th class=\"amount total\">৳ ")
                .append(money(rental.getFinalTotal()))
                .append("</th></tr></tfoot></table></section>\n")
                .append("<footer>Thank you for choosing RentWheels.</footer>\n")
                .append("</main>\n</body>\n</html>\n");
        return html.toString();
    }

    private static String detail(String label, String value) {
        return "<div class=\"detail-row\"><span>" + escapeHtml(label)
                + "</span><strong>" + escapeHtml(value) + "</strong></div>";
    }

    private static String costRow(String item, String details, String amount) {
        return "<tr><td>" + escapeHtml(item) + "</td><td>"
                + escapeHtml(details) + "</td><td class=\"amount\">"
                + escapeHtml(amount) + "</td></tr>\n";
    }

    private static String styles() {
        return ":root{--void:" + color(UITheme.BACKGROUND)
                + ";--surface:" + color(UITheme.SURFACE)
                + ";--cyan:" + color(UITheme.CYAN)
                + ";--text:" + color(UITheme.TEXT)
                + ";--muted:" + color(UITheme.MUTED)
                + ";--border:" + color(UITheme.BORDER)
                + ";--success:" + color(UITheme.SUCCESS)
                + ";--danger:" + color(UITheme.DANGER)
                + ";}*{box-sizing:border-box}body{margin:0;padding:32px;"
                + "background:var(--void);color:var(--text);font-family:"
                + "\"Segoe UI\",Arial,sans-serif;font-size:13px}"
                + ".invoice{max-width:900px;margin:0 auto;padding:36px;"
                + "background:var(--surface);border:1px solid var(--border)}"
                + ".top{display:flex;justify-content:space-between;gap:24px;"
                + "align-items:flex-start;padding-bottom:24px;border-bottom:2px solid var(--cyan)}"
                + ".brand{font:700 30px Consolas,monospace;color:var(--cyan)}"
                + ".tagline,.invoice-meta span,.rental-period span{font-size:10px;"
                + "letter-spacing:1.5px;color:var(--muted)}"
                + ".invoice-meta{display:flex;gap:24px;text-align:right}"
                + ".invoice-meta div{display:grid;gap:6px}.invoice-meta strong{font-family:Consolas,monospace}"
                + ".badge{padding:5px 9px;border:1px solid currentColor;border-radius:20px}"
                + ".badge.active{color:var(--danger)}.badge.completed{color:var(--success)}"
                + ".details{display:grid;grid-template-columns:1fr 1fr;gap:18px;margin:24px 0}"
                + ".detail-card{padding:16px;border:1px solid var(--border)}"
                + "h2{font:700 15px Consolas,monospace;color:var(--cyan);margin:0 0 14px}"
                + ".detail-row{display:flex;justify-content:space-between;gap:12px;"
                + "padding:6px 0;border-bottom:1px solid var(--border)}"
                + ".detail-row span{color:var(--muted)}.detail-row strong{text-align:right;overflow-wrap:anywhere}"
                + ".rental-period{display:flex;justify-content:space-between;gap:14px;"
                + "align-items:center;padding:14px;margin-bottom:26px;background:var(--void)}"
                + ".rental-period strong{font-family:Consolas,monospace}"
                + "table{width:100%;border-collapse:collapse}th,td{padding:12px 10px;"
                + "text-align:left;border-bottom:1px solid var(--border);vertical-align:top}"
                + "thead th{color:var(--cyan);font:700 11px Consolas,monospace;"
                + "text-transform:uppercase}td{overflow-wrap:anywhere}.amount{text-align:right;white-space:nowrap}"
                + "tfoot th{border-top:2px solid var(--cyan);border-bottom:0}"
                + ".total{font:700 20px Consolas,monospace;color:var(--cyan)}"
                + "footer{margin-top:30px;padding-top:16px;border-top:1px solid var(--border);"
                + "text-align:center;color:var(--muted)}"
                + "@media print{@page{size:A4;margin:14mm}body{padding:0;background:#fff;color:#111;"
                + "font-size:11px}.invoice{max-width:none;padding:0;border:0;background:#fff}"
                + ".brand,h2,thead th,.total{color:#111}.top{border-color:#333}"
                + ".badge{border-color:#555;color:#111!important}.details{gap:10px}"
                + ".detail-card{break-inside:avoid;border-color:#aaa}.detail-row,th,td{"
                + "border-color:#bbb}.rental-period{background:#f2f2f2}"
                + "footer{color:#444;border-color:#aaa}tr{break-inside:avoid}}";
    }

    private static String color(java.awt.Color color) {
        return String.format(Locale.ROOT, "#%02X%02X%02X",
                color.getRed(), color.getGreen(), color.getBlue());
    }

    private static String money(double amount) {
        return String.format(Locale.ROOT, "%,.2f", amount);
    }

    private static String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    private static String safeFileName(String value) {
        String safe = value == null ? "" : value.replaceAll(
                "[\\\\/:*?\"<>|]", "_").trim();
        return safe.isEmpty() ? "rental" : safe;
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static void writeAtomically(Path target, String content)
            throws IOException {
        Path temporaryFile = target.resolveSibling(
                target.getFileName().toString() + ".tmp");
        try {
            Files.write(temporaryFile, content.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
            Files.move(temporaryFile, target,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
