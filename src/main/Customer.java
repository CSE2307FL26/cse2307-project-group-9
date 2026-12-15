package main;

import java.util.List;
import java.util.ArrayList;

public class Customer {

    private List<BankAccount> accounts;
    private int size;            // number of open accounts
    private String username;
    private String password;

    // Creates a customer without login details (used by tests)
    public Customer() {
        this.username = null;
        this.password = null;

        initializeAccounts();
    }

    // Creates a customer with login details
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


    // Closes an account. Returns false if the account does not exist, is
    // already closed, is frozen, or is the customer's only open account.
    public boolean closeAccount(int accountNumber) {
        if (accountNumber < 0 || accountNumber >= accounts.size()) {
            return false;
        }
        BankAccount account = accounts.get(accountNumber);
        if (!account.getStatus() || account.isFrozen() || size <= 1) {
            return false;
        }

        // Closed accounts stay in the list but are marked inactive
        account.setBankStatus(false);
        account.setBankAmount(0);
        size--;
        return true;
    }

    // Returns the customer's open accounts, leaving out the one given
    public List<BankAccount> getOpenAccountsExcept(BankAccount excluded) {
        List<BankAccount> open = new ArrayList<>();
        for (BankAccount account : accounts) {
            if (account.getStatus() && account != excluded) {
                open.add(account);
            }
        }
        return open;
    }

    // Moves money between two of the customer's accounts
    public void transfer(BankAccount sender, BankAccount receiver, double amount) {
        if (sender == receiver) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        if (sender.isFrozen()) {
            throw new IllegalArgumentException("Cannot transfer money from a frozen account");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }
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

    public int getSize() {
        return size;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
