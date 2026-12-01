package main;


import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private List<Transaction> transactions;
    private int ID;

    public BankAccount(int accountID) {
        this.balance = 0;
        transactions = new ArrayList<>();
        this.ID = accountID;
    }

    public void deposit(double amount) {
        if(amount > 0) {
            this.balance += amount;
            Transaction transaction = new Transaction("Deposit", amount);
            transactions.add(transaction);
        } else {
            throw new IllegalArgumentException();
        }
    }


public void addInterestPayment(double amount) {

    // Interest payment must be positive
    if (amount <= 0) {
        throw new IllegalArgumentException(
            "Interest payment must be greater than zero."
        );
    }

    // Add interest to the account balance
    this.balance += amount;

    // Record the interest payment
    Transaction transaction =
        new Transaction("Interest", amount);

    transactions.add(transaction);
}


    public double getBalance() {
        return this.balance;
    }

    public void withdraw(double amount) {
    if (amount < 0) {
        throw new IllegalArgumentException("amount cannot be negative.");
    }
    if (amount > this.balance) {
        throw new IllegalArgumentException("Insufficient funds.");
    }
    this.balance -= amount;
    Transaction transaction = new Transaction("Withdrawal", amount);
    transactions.add(transaction);
}



    public List<Transaction> getTransactionHistory() {
        return transactions;
    }

    public int getAccountId() {
        return ID;
    }
 
}
