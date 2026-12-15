package main;

import java.util.List;

// Lets a logged-in customer change their password or username.
// Changes are made to the Customer (used to log in) and, for logins saved
// in passwords.txt, to the PasswordManager so they last after a restart.
public class SettingsMenu {

    private static final int MIN_PASSWORD_LENGTH = 4;

    private PasswordManager passwordManager;
    private InputReader input;
    private List<Customer> customers;   // every customer, to check usernames

    public SettingsMenu(PasswordManager passwordManager, InputReader input, List<Customer> customers) {
        this.passwordManager = passwordManager;
        this.input = input;
        this.customers = customers;
    }

    public void changePassword(Customer customer) {
        System.out.print("Enter current password: ");
        if (!customer.login(customer.getUsername(), input.readWord())) {
            System.out.println("Incorrect password. No changes made.");
            return;
        }

        String newPw = "";
        while (newPw.length() < MIN_PASSWORD_LENGTH) {
            System.out.print("New password (at least " + MIN_PASSWORD_LENGTH + " characters): ");
            newPw = input.readWord();
        }

        customer.setPassword(newPw);
        if (passwordManager.accountExists(customer.getUsername())) {
            passwordManager.changePassword(customer.getUsername(), newPw);
        }

        System.out.println("Password changed.");
    }

    // Returns the customer's username after the change (unchanged if it failed)
    public String changeUsername(Customer customer) {
        String currentId = customer.getUsername();

        System.out.print("Enter new username: ");
        String newId = input.readWord();

        if (usernameTaken(newId)) {
            System.out.println("That username is taken. No changes made.");
            return currentId;
        }

        if (passwordManager.accountExists(currentId)) {
            passwordManager.changeId(currentId, newId);
        }
        customer.setUsername(newId);

        System.out.println("Username changed to " + newId);
        return newId;
    }

    private boolean usernameTaken(String username) {
        if (passwordManager.accountExists(username)) {
            return true;
        }
        for (Customer c : customers) {
            if (username.equals(c.getUsername())) {
                return true;
            }
        }
        return false;
    }
}
