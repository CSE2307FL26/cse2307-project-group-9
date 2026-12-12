
package main;

import java.util.List;
import java.util.ArrayList;

public class Customer {

    public static final int MIN_PASSWORD_LENGTH = 5;

    private List<BankAccount> accounts;
    private int size;
    private String password;

    public Customer() {
        // First account's ID starts at 0
        BankAccount userAccount = new BankAccount(0);
        accounts = new ArrayList<>();
        accounts.add(userAccount);
        this.size = 1;
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    // Opens a new bank account
    public BankAccount openAccount() {
        BankAccount newAccount = new BankAccount(accounts.size());
        accounts.add(newAccount);
        size++;
        return newAccount;
    }

    // Checks whether a password meets the requirements
    public static boolean isValidPassword(String password) {
        return password != null
                && password.length() >= MIN_PASSWORD_LENGTH
                && !password.isBlank()
                && password.chars().noneMatch(Character::isWhitespace);
    }

    // Creates a password for the customer
    public void setPassword(String password) {

        // Prevent unauthorized password changes
        if (hasPassword()) {
            throw new IllegalStateException(
                    "A password has already been created.");
        }

        // Check whether the password is valid
        if (!isValidPassword(password)) {
            throw new IllegalArgumentException(
                    "Password must contain at least "
                    + MIN_PASSWORD_LENGTH
                    + " characters and no whitespace.");
        }

        this.password = password;
    }

    // Checks whether the customer has created a password
    public boolean hasPassword() {
        return password != null;
    }

    // Checks whether the attempted password is correct
    public boolean checkPassword(String attempt) {
        return hasPassword() && password.equals(attempt);
    }

    // Closes an existing bank account
    public boolean closeAccount(int accountNumber) {

        // Find the account
        BankAccount account = getAccounts().get(accountNumber);

        // Check whether the account exists
        if (account == null) {
            return false;
        }

        // Set the account status to false and balance to zero
        accounts.get(accountNumber).setBankStatus(false);
        accounts.get(accountNumber).setBankAmount(0);
        size--;

        return true;
    }

    // Transfers money between two bank accounts
    public void transfer(BankAccount sender,
                         BankAccount receiver,
                         double amount) {

        // Prevent transferring to the same account
        if (sender == receiver) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account");
        }

        // Prevent negative or zero transfers
        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be positive");
        }

        // Check whether the sender has enough money
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException(
                    "Insufficient funds");
        }

        // Complete the transfer
        sender.withdraw(amount);
        receiver.deposit(amount);
    }

    // Returns the number of active accounts
    public int getSize() {
        return size;
    }
}
