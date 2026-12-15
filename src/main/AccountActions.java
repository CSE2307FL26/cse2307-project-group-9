package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AccountActions {

    private Customer customer;
    private BankAccount currentAccount;
    private Scanner keyboardInput;

    public AccountActions(Customer customer, Scanner keyboardInput) {
        this.customer = customer;
        this.keyboardInput = keyboardInput;
        this.currentAccount = customer.getAccounts().get(0);
    }

    // ---------- Money ----------

    public void performDeposit() {
        double amount = askForAmount("How much would you like to deposit: ");
        try {
            currentAccount.deposit(amount);
            System.out.println("Deposit successful.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void performWithdraw() {
        double amount = askForAmount("How much would you like to withdraw? ");
    if (currentAccount.wouldOverdraw(amount)) {
        System.out.println("Warning: this would overdraw your account. "
                + "Your balance is $" + currentAccount.getBalance() + ".");
        System.out.println("Withdrawal cancelled.");
        return;
    }
    try {
        currentAccount.withdraw(amount);
        System.out.println("Withdrawal successful.");
    } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage());
    }
    }

    public void performTransfer() {
        System.out.println("You are currently in account " + currentAccount.getAccountId());
        BankAccount receiver = chooseOpenAccount("Account to transfer to: ");
        double amount = askForAmount("Enter the amount to transfer: ");
        try {
            customer.transfer(currentAccount, receiver, amount);
            System.out.println("Transfer successful!");
            System.out.println("Account " + currentAccount.getAccountId() + " balance: $" + currentAccount.getBalance());
            System.out.println("Account " + receiver.getAccountId() + " balance: $" + receiver.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    public void currentBalance() {
        System.out.println("Your current balance is $" + currentAccount.getBalance());
    }

    public void makeAdditionalBankAccount() {
        customer.openAccount();
        BankAccount newest = customer.getAccounts().get(customer.getSize() - 1);
        System.out.println("Made a new account with ID " + newest.getAccountId());
    }

    public void switchBankAccounts() {
        System.out.println("You are currently in account " + currentAccount.getAccountId());
        currentAccount = chooseOpenAccount("Account to switch to: ");
        System.out.println("Switched to account " + currentAccount.getAccountId());
    }

    public void performCloseAccount() {
        int id = currentAccount.getAccountId();
        if (!askToConfirm("Are you sure you want to close account " + id + "? (yes/no): ")) {
            System.out.println("Account closure cancelled.");
            return;
        }
        if (!customer.closeAccount(id)) {
            System.out.println("Unable to close account.");
            return;
        }
        System.out.print("Your account has been successfully closed!");
        moveToLastOpenAccount();
        System.out.println(" You are now in account " + currentAccount.getAccountId());
    }



    public void showTransactionHistory() {
        printTransactions(currentAccount.getTransactionHistory());
    }

    public void showAccountHistory() {
        System.out.println("Accounts");
        System.out.println("--------------------------------");
        for (BankAccount b : customer.getAccounts()) {
            boolean isCurrent = b.getAccountId() == currentAccount.getAccountId();
            System.out.println("Account ID: " + b.getAccountId() + (isCurrent ? "   [CURRENT ACCOUNT]" : ""));
            System.out.println("Balance: " + b.getBalance());
            System.out.println("Status: " + (b.getStatus() ? "Active" : "Closed"));
            System.out.println();
        }
    }

    public void showCompleteTransactionHistory() {
        System.out.println("Complete Transaction History");
        System.out.println("--------------------------------");
        List<Transaction> all = new ArrayList<>();
        for (BankAccount account : customer.getAccounts()) {
            all.addAll(account.getTransactionHistory());
        }
        all.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));   // newest first
        printTransactions(all);
    }

    public void showCompleteBankingHistory() {
        System.out.println("================================");
        System.out.println("BANKING HISTORY");
        System.out.println("================================\n");
        showAccountHistory();
        showCompleteTransactionHistory();
        System.out.println("================================");
    }

    public void searchTransactionHistoryByType() {
        System.out.println("You are currently in account " + currentAccount.getAccountId());
        System.out.println("Search for: 1 = Deposits, 2 = Withdrawals");
        int choice = keyboardInput.nextInt();
        String type = (choice == 1) ? "Deposit" : (choice == 2) ? "Withdrawal" : null;
        if (type == null) {
            System.out.println("Invalid choice.");
            return;
        }
        System.out.println(type + "s:");
        printTransactions(currentAccount.getType(type));
    }

   
    private double askForAmount(String prompt) {
        double amount = -1;
        while (amount < 0) {
            System.out.print(prompt);
            amount = keyboardInput.nextDouble();
        }
        return amount;
    }

    private BankAccount chooseOpenAccount(String prompt) {
        for (BankAccount a : customer.getAccounts()) {
            if (a.getStatus()) {
                System.out.print("Account: " + a.getAccountId() + "   ");
            }
        }
        System.out.println();
        while (true) {
            System.out.print(prompt);
            int selection = keyboardInput.nextInt();
            if (selection >= 0 && selection < customer.getSize()
                    && customer.getAccounts().get(selection).getStatus()) {
                return customer.getAccounts().get(selection);
            }
            System.out.println("That isn't an open account. Try again.");
        }
    }

    private boolean askToConfirm(String prompt) {
        System.out.print(prompt);
        return keyboardInput.next().equalsIgnoreCase("yes");
    }

    private void moveToLastOpenAccount() {
        List<BankAccount> accounts = customer.getAccounts();
        for (int i = accounts.size() - 1; i >= 0; i--) {
            if (accounts.get(i).getStatus()) {
                currentAccount = accounts.get(i);
                return;
            }
        }
    }

    private void printTransactions(List<Transaction> list) {
        if (list.isEmpty()) {
            System.out.println("No transaction history");
            return;
        }
        for (Transaction t : list) {
            System.out.println(formatTransaction(t));
        }
    }

    private String formatTransaction(Transaction t) {
        String symbol = "";
        if (t.getType().equals("Deposit")) symbol = "+$";
        else if (t.getType().equals("Withdrawal")) symbol = "-$";
        return t.getDate() + " | ID: " + t.getID() + " | " + t.getType() + " | " + symbol + t.getAmount();
    }
}