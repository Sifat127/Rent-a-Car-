package manager;

import model.Customer;
import java.util.ArrayList;

public class CustomerManager {

    private ArrayList<Customer> customers;

    public CustomerManager() {
        customers = new ArrayList<>();
    }

    public boolean registerCustomer(Customer customer) {

        if (findCustomer(customer.getUserId()) != null ||
            findByUsername(customer.getUsername()) != null) {
            return false;
        }

        customers.add(customer);
        return true;
    }

    public Customer findCustomer(String userId) {

        for (Customer customer : customers) {

            if (customer.getUserId().equalsIgnoreCase(userId)) {
                return customer;
            }
        }

        return null;
    }

    public Customer findByUsername(String username) {

        for (Customer customer : customers) {

            if (customer.getUsername().equalsIgnoreCase(username)) {
                return customer;
            }
        }

        return null;
    }

    public boolean updateCustomer(String userId, String fullName,
                                  String phone, String password) {

        Customer customer = findCustomer(userId);

        if (customer == null) {
            return false;
        }

        customer.setFullName(fullName);
        customer.setPhone(phone);
        customer.setPassword(password);

        return true;
    }

    public boolean deleteCustomer(String userId) {
        Customer customer = findCustomer(userId);
        if (customer == null) {
            return false;
        }
        customers.remove(customer);
        return true;
    }

    public ArrayList<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

}
