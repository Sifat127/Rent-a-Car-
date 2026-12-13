package model;

import java.time.LocalDate;
import java.util.Locale;

public class PromoCode {

    private String code;
    private int discountPercent;
    private LocalDate expiryDate;
    private boolean active;

    public PromoCode(String code, int discountPercent, LocalDate expiryDate,
                     boolean active) {
        setCode(code);
        setDiscountPercent(discountPercent);
        this.expiryDate = expiryDate;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = Math.max(0, Math.min(100, discountPercent));
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isValid() {
        return active && !isExpired();
    }
}
