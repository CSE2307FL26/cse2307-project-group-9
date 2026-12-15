package main;

import java.util.ArrayList;
import java.util.List;

// Shows a logged-in customer's accounts and transactions.
// Each method is given the account the customer is currently in.
public class HistoryMenu {

    private static final String[] TYPES = {"Deposit", "Withdrawal", "Interest", "Fee"};

    private Customer customer;
    private InputReader input;

    public HistoryMenu(Customer customer, InputReader input) {
        this.customer = customer;
        this.input = input;
    }

    // Transactions in the current account, oldest first
    public void showTransactionHistory(BankAccount current) {
        List<Transaction> history = current.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("No transaction history");
            return;
        }
        for (Transaction t : history) {
            System.out.println(t.getDate() + " | " + t.getType() + " | " +
                symbolFor(t) + money(t.getAmount()));
        }
    }

    // Every account the customer has, open or closed
    public void showAccountHistory(BankAccount current) {
        System.out.println("Accounts");
        System.out.println("--------------------------------");

        for (BankAccount b : customer.getAccounts()) {
            String marker = (b == current) ? "   [CURRENT ACCOUNT]" : "";
            System.out.println("Account ID: " + b.getAccountId() + marker);
            System.out.println("Balance: $" + money(b.getBalance()));
            if (b.hasLowBalanceWarning()) {
                System.out.println("Low-balance warning: $" + money(b.getLowBalanceLimit()));
            }
            System.out.println("Status: " + statusOf(b));
            System.out.println();
        }
    }

    // Transactions from all accounts together, newest first
    public void showCompleteTransactionHistory() {
        System.out.println("Complete Transaction History");
        System.out.println("--------------------------------");

        List<Transaction> allTransactions = new ArrayList<>();
        for (BankAccount account : customer.getAccounts()) {
            allTransactions.addAll(account.getTransactionHistory());
        }
        allTransactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

        if (allTransactions.isEmpty()) {
            System.out.println("No transaction history");
        }
        for (Transaction t : allTransactions) {
            System.out.println(t.getDate() + " | ID: " + t.getID() + " | " + t.getType() + " | " +
                symbolFor(t) + money(t.getAmount()));
        }
    }

    public void showCompleteBankingHistory(BankAccount current) {
        System.out.println("================================");
        System.out.println("BANKING HISTORY");
        System.out.println("================================");
        System.out.println();
        showAccountHistory(current);
        System.out.println();
        showCompleteTransactionHistory();
        System.out.println("================================");
    }

    // Lists the current account's transactions of one type
    public void searchTransactionHistoryByType(BankAccount current) {
        System.out.println("You are currently in bank account " + current.getAccountId());
        System.out.println("What type of transaction are you searching for?");
        System.out.println("'1' for Deposit, '2' for Withdrawal, '3' for Interest, '4' for Fee");

        String type = TYPES[input.readChoice("Enter 1, 2, 3 or 4: ", TYPES.length) - 1];
        List<Transaction> matches = current.getType(type);
        System.out.println(type + " transactions:");

        if (matches.isEmpty()) {
            System.out.println("No transactions of this type");
        }
        for (Transaction t : matches) {
            System.out.println(t.getDate() + " | ID: " + t.getID() + " | $" + money(t.getAmount()));
        }
    }

    private String statusOf(BankAccount account) {
        if (!account.getStatus()) {
            return "Closed";
        }
        return account.isFrozen() ? "Frozen" : "Active";
    }

    // "+$" for money in, "-$" for money out (withdrawals and fees)
    private String symbolFor(Transaction t) {
        if (t.getType().equals("Withdrawal") || t.getType().equals("Fee")) {
            return "-$";
        }
        return "+$";
    }

    private String money(double amount) {
        return String.format("%.2f", amount);
    }
}
