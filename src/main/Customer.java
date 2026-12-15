
package main;

import java.util.List;
import java.util.ArrayList;

public class Customer {

    private List<BankAccount> accounts;

    // New login variables
    private String username;
    private String password;

    // Original constructor
    private int size;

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
        this.size = 1;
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

        size++;
        return newAccount;
    }


    public boolean checkPassword(String attempt) {
        return password != null && password.equals(attempt);
    }

    public boolean closeAccount(int accountNumber) {

        // Check whether the account exists
        if (accountNumber < 0 || accountNumber >= accounts.size()) {
            return false;
        }

        BankAccount account = accounts.get(accountNumber);

        // An account that is already closed cannot be closed again,
        // and the customer must always keep at least one open account
        if (!account.getStatus() || size <= 1) {
            return false;
        }

        //Remove the account from the bank by setting its status as false
        account.setBankStatus(false);
        account.setBankAmount(0);
        size--;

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public int getSize() {
        return size;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
