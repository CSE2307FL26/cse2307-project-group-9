package main;


import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private List<Transaction> transactions;
    private int ID;
    private boolean active;
    private boolean frozen;           // set by the administrator
    private double lowBalanceLimit;   // 0 means the warning is off

    public BankAccount(int accountID) {
        this.balance = 0;
        transactions = new ArrayList<>();
        this.ID = accountID;
        this.active = true;
        this.frozen = false;
        this.lowBalanceLimit = 0;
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
    Transaction transaction = new Transaction("Interest", amount, ID);

    transactions.add(transaction);
}

public void deductFee(double amount) {

    // Check whether the account is active
    if (!active) {
        throw new IllegalArgumentException("Cannot collect fees from a closed account.");
    }

    // Fee must be a valid positive amount
    if (!Double.isFinite(amount) || amount <= 0) {
        throw new IllegalArgumentException("Fee must be greater than zero and finite.");
    }

    // Fee cannot be more than the account has
    if (wouldOverdraw(amount)) {
        throw new IllegalArgumentException("Insufficient funds.");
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
        if (frozen) {
            throw new IllegalArgumentException("Cannot withdraw from a frozen account.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (wouldOverdraw(amount)) {
            throw new IllegalArgumentException("Insufficient funds.");
        }
        this.balance -= amount;
        Transaction transaction = new Transaction("Withdrawal", amount, ID);
        transactions.add(transaction);
    }

    // True if taking out this amount would leave a negative balance
    public boolean wouldOverdraw(double amount) {
        return amount > balance;
    }

    // ---------- Low-balance warning ----------

    // Sets the balance the customer wants to be warned about going below.
    // 0 turns the warning off.
    public void setLowBalanceLimit(double limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Low-balance warning amount cannot be negative.");
        }
        this.lowBalanceLimit = limit;
    }

    public double getLowBalanceLimit() {
        return lowBalanceLimit;
    }

    public boolean hasLowBalanceWarning() {
        return lowBalanceLimit > 0;
    }

    // True if taking out this amount would leave less than the warning amount
    public boolean wouldGoBelowLowBalance(double amount) {
        return hasLowBalanceWarning() && balance - amount < lowBalanceLimit;
    }



    public List<Transaction> getTransactionHistory() {
        return transactions;
    }

    public int getAccountId() {
        return ID;
    }

    public boolean getStatus() {
        return active;
    }

    // A frozen account stays open, but money cannot be taken out of it
    public boolean isFrozen() {
        return frozen;
    }

    // Only the administrator freezes accounts (see Administrator)
    void setFrozen(boolean frozen) {
        if (!active) {
            throw new IllegalArgumentException("Cannot change the status of a closed account.");
        }
        this.frozen = frozen;
    }

    public void setBankStatus(boolean status) {
        active = status;
    }

    public void setBankAmount(double n) {
        balance = n;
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
 
}
