package main;

import java.util.ArrayList;
import java.util.List;

// Keeps track of every customer of the bank. New customers are also saved
// with PasswordManager so they can log in the next time the app runs.
public class Bank {

    private List<Customer> customers;
    private PasswordManager passwordManager;

    public Bank(Customer firstCustomer, PasswordManager passwordManager) {
        this.customers = new ArrayList<>();
        this.customers.add(firstCustomer);
        this.passwordManager = passwordManager;

        loadSavedCustomers();
    }

    // Creates a customer for every login saved by PasswordManager
    private void loadSavedCustomers() {
        for (String username : passwordManager.getAllIds()) {
            if (findCustomer(username) == null) {
                customers.add(new Customer(username, passwordManager.getPassword(username)));
            }
        }
    }

    // Returns the customer with this username, or null if there is none
    public final Customer findCustomer(String username) {
        for (Customer c : customers) {
            if (c.getUsername() != null && c.getUsername().equals(username)) {
                return c;
            }
        }
        return null;
    }

    // Adds a new customer and saves their login
    public Customer addCustomer(String username, String password) {
        Customer newCustomer = new Customer(username, password);
        customers.add(newCustomer);
        passwordManager.addPassword(username, password);
        return newCustomer;
    }

    public List<Customer> getCustomers() {
        return customers;
    }
}
