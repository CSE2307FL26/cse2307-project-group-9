package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private List<Transaction> transactions;
    private int ID;
    private boolean active;

    public BankAccount(int accountID) {
        this.balance = 0;
        this.transactions = new ArrayList<>();
        this.ID = accountID;
        this.active = true;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }
        this.balance += amount;
        transactions.add(new Transaction("Deposit", amount, ID));
    }

    public void withdraw(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        if (wouldOverdraw(amount)) {
            throw new IllegalArgumentException("Insufficient funds.");
        }
        this.balance -= amount;
        transactions.add(new Transaction("Withdrawal", amount, ID));
    }

    public boolean wouldOverdraw(double amount) {
        return amount > balance;
    }

    public double getBalance() {
        return this.balance;
    }

    public List<Transaction> getTransactionHistory() {
        return transactions;
    }

    public List<Transaction> getType(String type) {
        List<Transaction> listType = new ArrayList<>();
        for (Transaction t : transactions) {
            if (t.getType().equals(type)) {
                listType.add(t);
            }
        }
        return listType;
    }

    public int getAccountId() {
        return ID;
    }

    public boolean getStatus() {
        return active;
    }

    public void setBankStatus(boolean status) {
        active = status;
    }

    public void setBankAmount(double n) {
        balance = n;
    }
}