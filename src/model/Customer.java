package model;

public class Customer extends User {

    public Customer(String userId, String fullName, String username,
                    String password, String phone) {

        super(userId, fullName, username, password, phone);
    }

    @Override
    public String getRole() {
        return "Customer";
    }
}
