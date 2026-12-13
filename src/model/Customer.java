package model;

public class Customer extends User {

    private int loyaltyPoints;
    private boolean blacklisted;

    public Customer(String userId, String fullName, String username,
                    String password, String phone) {
        this(userId, fullName, username, password, phone, 0, false);
    }

    public Customer(String userId, String fullName, String username,
                    String password, String phone, int loyaltyPoints,
                    boolean blacklisted) {
        super(userId, fullName, username, password, phone);
        this.loyaltyPoints = Math.max(0, loyaltyPoints);
        this.blacklisted = blacklisted;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = Math.max(0, loyaltyPoints);
    }

    public void addLoyaltyPoints(int points) {
        long updatedPoints = (long) loyaltyPoints + points;
        loyaltyPoints = (int) Math.max(0L,
                Math.min(Integer.MAX_VALUE, updatedPoints));
    }

    public boolean isBlacklisted() {
        return blacklisted;
    }

    public void setBlacklisted(boolean blacklisted) {
        this.blacklisted = blacklisted;
    }

    public String getLoyaltyTier() {
        if (loyaltyPoints >= 100) {
            return "Gold";
        }
        if (loyaltyPoints >= 50) {
            return "Silver";
        }
        return "Bronze";
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
