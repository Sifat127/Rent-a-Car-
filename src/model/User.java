package model;

public abstract class User {

    private String userId;
    private String fullName;
    private String username;
    private String password;
    private String phone;

    public User(String userId, String fullName, String username,
                String password, String phone) {

        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.phone = phone;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public abstract String getRole();

    public void displayDetails() {

        System.out.println("User ID: " + userId);
        System.out.println("Name: " + fullName);
        System.out.println("Username: " + username);
        System.out.println("Phone: " + phone);
        System.out.println("Role: " + getRole());
    }
}
