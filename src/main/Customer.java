
package main;

import java.util.List;
import java.util.ArrayList;

public class Customer {

    private List<BankAccount> accounts;

    // New login variables
    private String username;
    private String password;

    // Original constructor
    public Customer() {
        this.username = null;
        this.password = null;

        initializeAccounts();
    }

    // New constructor that creates a customer with login credentials
    public Customer(String username, String password) {

        if (username == null || username.isBlank() ||
            password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                "Username and password cannot be empty."
            );
        }

        this.username = username;
        this.password = password;

        initializeAccounts();
    }

    // Initializes the customer's first bank account
    private void initializeAccounts() {

        // First account ID starts at 0
        BankAccount userAccount = new BankAccount(0);

        accounts = new ArrayList<BankAccount>();
        accounts.add(userAccount);
    }

    // Login functionality
    public boolean login(String username, String password) {

        if (username == null || password == null) {
            return false;
        }

        return this.username != null &&
               this.password != null &&
               this.username.equals(username) &&
               this.password.equals(password);
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    // Opens a new BankAccount
    public BankAccount openAccount() {

        BankAccount newAccount = new BankAccount(accounts.size());

        accounts.add(newAccount);

        return newAccount;
    }

    public int getSize() {
        return accounts.size();
    }

    public boolean closeAccount(int accountNumber) {

        // Find the account
        BankAccount account = getAccounts().get(accountNumber);

        // Check whether the account exists
        if (account == null) {
            return false;
        }

        // Remove the account
        accounts.remove(accountNumber);

        return true;
    }

    public void transfer(BankAccount sender,
                         BankAccount receiver,
                         double amount) {

        // Prevent transferring to the same account
        if (sender == receiver) {
            throw new IllegalArgumentException(
                "Cannot transfer to the same account"
            );
        }

        // Prevent negative or zero transfers
        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Transfer amount must be positive"
            );
        }

        // Check whether sender has enough money
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException(
                "Insufficient funds"
            );
        }

        // Complete transfer
        sender.withdraw(amount);
        receiver.deposit(amount);
    }
}
