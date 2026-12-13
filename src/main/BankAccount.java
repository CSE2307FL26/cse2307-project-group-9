package main;


import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private List<Transaction> transactions;
    private int ID;
    private String password;
    private boolean active;

    public BankAccount(int accountID) {
        this.balance = 0;
        transactions = new ArrayList<>();
        this.ID = accountID;
        this.active = true;
    }

    public void deposit(double amount) {
        if(amount > 0) {
            this.balance += amount;
            Transaction transaction = new Transaction("Deposit", amount, ID);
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
        new Transaction("Interest", amount, ID);

    transactions.add(transaction);
}

public void deductFee(double amount ) {

    // Check whether the account is active
    if (!active) {
        throw new IllegalArgumentException("Cannot collect fees form a closed account.");
    }

    // Fee must be a valid positive amount
    if (!Double.isFinite(amount) || amount <= 0) {
        throw new IllegalArgumentException("Fee must be greater than zero and finite.");
    }

    // Deduct fee from account balance
    this.balance -= amount;

    // Record fee in transaction history
    Transaction transaction = new Transaction("Fee", amount, ID);
    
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
    Transaction transaction = new Transaction("Withdrawal", amount, ID);
    transactions.add(transaction);
}



    public List<Transaction> getTransactionHistory() {
        return transactions;
    }

    public int getAccountId() {
        return ID;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String attempt) {
        return this.password.equals(attempt);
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

    public List<Transaction> getType(String type) {
        List<Transaction> listType = new ArrayList<>();
        if (type.equals("Deposit")) {
            for (Transaction t : transactions) {
                if (t.getType().equals("Deposit")) {
                    listType.add(t);
                }
            }
        } else if (type.equals("Withdrawal")) {
            for (Transaction t : transactions) {
                if (t.getType().equals("Withdrawal")) {
                    listType.add(t);
                }
            }
        }
        return listType;
    }
 
}
