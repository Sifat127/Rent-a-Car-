package model;

public class Admin extends User {

    public Admin(String userId, String fullName, String username,
                 String password, String phone) {

        super(userId, fullName, username, password, phone);
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
