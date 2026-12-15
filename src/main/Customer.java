
package main;

import java.util.List;
import java.util.ArrayList;

public class Customer {

    private List<BankAccount> accounts;
    private int size;
    private String password;

    public static final int MIN_PASSWORD_LENGTH = 4;

    // Constructor
    public Customer() {

        // First account ID starts at 0
        BankAccount userAccount = new BankAccount(0);

        accounts = new ArrayList<>();
        accounts.add(userAccount);

        this.size = 1;
    }

    // Return all customer accounts
    public List<BankAccount> getAccounts() {
        return accounts;
    }

    // Open a new bank account
    public BankAccount openAccount() {

        BankAccount newAccount =
            new BankAccount(accounts.size());

        accounts.add(newAccount);
        size++;

        return newAccount;
    }

    // Close an existing bank account
    public boolean closeAccount(int accountNumber) {

        // Check whether the account number is valid
        if (accountNumber < 0 ||
            accountNumber >= accounts.size()) {

            return false;
        }

        BankAccount account = accounts.get(accountNumber);

        // Prevent closing nonexistent or closed accounts
        if (account == null || !account.getStatus()) {
            return false;
        }

        // Prevent customers from closing frozen accounts
        if (account.isFrozen()) {
            return false;
        }

        // Close the account
        account.setBankStatus(false);
        account.setBankAmount(0);

        size--;

        return true;
    }

    // Transfer money between accounts
    public void transfer(BankAccount sender,
                         BankAccount receiver,
                         double amount) {

        // Prevent transfers involving nonexistent accounts
        if (sender == null || receiver == null) {
            throw new IllegalArgumentException(
                "Bank account cannot be null."
            );
        }

        // Prevent transferring to the same account
        if (sender == receiver) {
            throw new IllegalArgumentException(
                "Cannot transfer to the same account."
            );
        }

        // Prevent transfers involving closed accounts
        if (!sender.getStatus() || !receiver.getStatus()) {
            throw new IllegalArgumentException(
                "Cannot transfer money using a closed account."
            );
        }

        // Prevent outgoing transfers from frozen accounts
        if (sender.isFrozen()) {
            throw new IllegalArgumentException(
                "Cannot transfer money from a frozen account."
            );
        }

        // Prevent invalid transfer amounts
        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                "Transfer amount must be positive."
            );
        }

        // Check whether sender has enough money
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException(
                "Insufficient funds."
            );
        }

        // Complete the transfer
        sender.withdraw(amount);
        receiver.deposit(amount);
    }

    // Check whether the customer has a password
    public boolean hasPassword() {
        return password != null;
    }

    // Validate a password
    public static boolean isValidPassword(String password) {

        return password != null &&
               !password.isBlank() &&
               password.length() >= MIN_PASSWORD_LENGTH;
    }

    // Verify the customer's password
    public boolean checkPassword(String attempt) {

        return password != null &&
               password.equals(attempt);
    }

    // Change the customer's existing password
    public boolean changePassword(String currentPassword,
                                  String newPassword) {

        // Verify the current password
        if (!checkPassword(currentPassword)) {
            return false;
        }

        // Validate the new password
        if (!isValidPassword(newPassword)) {
            return false;
        }

        // Update the password
        setPassword(newPassword);

        return true;
    }

    // Return the customer's password
    public String getPassword() {
        return password;
    }

    // Return the number of active accounts
    public int getSize() {
        return size;
    }

    // Set the customer's password
    public void setPassword(String password) {
        this.password = password;
    }
}
