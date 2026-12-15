
package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private List<Transaction> transactions;
    private int ID;
    private String password;
    private boolean active;
    private boolean frozen;

    // Constructor
    public BankAccount(int accountID) {
        this.balance = 0;
        this.transactions = new ArrayList<>();
        this.ID = accountID;
        this.active = true;
        this.frozen = false;
    }

    // Deposit money into the account
    public void deposit(double amount) {

        if (amount > 0 && Double.isFinite(amount)) {

            this.balance += amount;

            Transaction transaction =
                new Transaction("Deposit", amount, ID);

            transactions.add(transaction);

        } else {
            throw new IllegalArgumentException(
                "Deposit amount must be positive."
            );
        }
    }

    // Withdraw money from the account
    public void withdraw(double amount) {

        // Prevent withdrawals from frozen accounts
        if (frozen) {
            throw new IllegalArgumentException(
                "Cannot withdraw from a frozen account."
            );
        }

        // Prevent withdrawals from closed accounts
        if (!active) {
            throw new IllegalArgumentException(
                "Cannot withdraw from a closed account."
            );
        }

        if (amount < 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                "Invalid withdrawal amount."
            );
        }

        if (amount > this.balance) {
            throw new IllegalArgumentException(
                "Insufficient funds."
            );
        }

        this.balance -= amount;

        Transaction transaction =
            new Transaction("Withdrawal", amount, ID);

        transactions.add(transaction);
    }

    // Add an administrator interest payment
    public void addInterestPayment(double amount) {

        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                "Interest payment must be greater than zero."
            );
        }

        this.balance += amount;

        Transaction transaction =
            new Transaction("Interest", amount, ID);

        transactions.add(transaction);
    }

    // Collect an administrator fee
    public void deductFee(double amount) {

        if (!active) {
            throw new IllegalArgumentException(
                "Cannot collect fees from a closed account."
            );
        }

        if (amount <= 0 || !Double.isFinite(amount)) {
            throw new IllegalArgumentException(
                "Fee must be greater than zero and finite."
            );
        }

        if (amount > this.balance) {
            throw new IllegalArgumentException(
                "Insufficient funds."
            );
        }

        this.balance -= amount;

        Transaction transaction =
            new Transaction("Fee", amount, ID);

        transactions.add(transaction);
    }

    // Return whether the account is frozen
    public boolean isFrozen() {
        return frozen;
    }

    // Freeze or unfreeze the account
    void setFrozen(boolean frozen) {

        // Closed accounts cannot be frozen or unfrozen
        if (!active) {
            throw new IllegalArgumentException(
                "Cannot change the status of a closed account."
            );
        }

        this.frozen = frozen;
    }

    // Return the current account balance
    public double getBalance() {
        return this.balance;
    }

    // Return the transaction history
    public List<Transaction> getTransactionHistory() {
        return transactions;
    }

    // Return the account ID
    public int getAccountId() {
        return ID;
    }

    // Set the account password
    public void setPassword(String password) {
        this.password = password;
    }

    // Verify the account password
    public boolean checkPassword(String attempt) {
        return this.password != null &&
               this.password.equals(attempt);
    }

    // Return whether the account is active
    public boolean getStatus() {
        return active;
    }

    // Change the active or closed status
    public void setBankStatus(boolean status) {
        active = status;
    }

    // Set the account balance
    public void setBankAmount(double n) {
        balance = n;
    }

    // Search transaction history by transaction type
    public List<Transaction> getType(String type) {

        List<Transaction> listType = new ArrayList<>();

        for (Transaction t : transactions) {

            if (t.getType().equals(type)) {
                listType.add(t);
            }
        }

        return listType;
    }
}
