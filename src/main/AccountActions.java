package main;

import java.util.ArrayList;
import java.util.List;

// Everything a logged-in customer can do from the customer menu.
// MainMenu creates one of these each time a customer logs in.
public class AccountActions {

    private Customer customer;
    private BankAccount currentAccount;
    private InputReader input;

    public AccountActions(Customer customer, InputReader input) {
        this.customer = customer;
        this.input = input;

        // Each login starts in the customer's first open account
        for (BankAccount a : customer.getAccounts()) {
            if (a.getStatus()) {
                this.currentAccount = a;
                break;
            }
        }
    }

    public BankAccount getCurrentAccount() {
        return currentAccount;
    }

    public Customer getCustomer() {
        return customer;
    }

    // ---------- Money ----------

    public void performDeposit() {
        double amount = askForAmount("How much would you like to deposit: ");

        currentAccount.deposit(amount);

        System.out.println("Deposit successful!");
        System.out.println("New balance: $" + money(currentAccount.getBalance()));
    }

    public void performWithdraw() {
        double amount = askForAmount("How much would you like to withdraw? ");

        // Warn the customer instead of letting the account go negative
        if (currentAccount.wouldOverdraw(amount)) {
            System.out.println(
                "Warning: this would overdraw your account. Your balance is $" +
                money(currentAccount.getBalance()) + "."
            );
            System.out.println("Withdrawal cancelled.");
            return;
        }

        if (!confirmLowBalance(currentAccount, amount)) {
            System.out.println("Withdrawal cancelled.");
            return;
        }

        try {
            currentAccount.withdraw(amount);
            System.out.println("Withdrawal successful.");
            System.out.println("New balance: $" + money(currentAccount.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void performTransfer() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("Which bank account would you like to transfer to?");

        BankAccount receiver = chooseOpenAccount(currentAccount,
            "Enter account ID for account you want to transfer money to: ");

        if (receiver == null) {
            System.out.println("You need another open account to transfer to.");
            return;
        }

        System.out.print("Enter the amount to transfer: ");
        double amount = input.readDouble();

        // Only warn for transfers that could otherwise go through
        if (amount > 0 && !currentAccount.wouldOverdraw(amount)
                && !confirmLowBalance(currentAccount, amount)) {
            System.out.println("Transfer cancelled.");
            return;
        }

        try {
            customer.transfer(currentAccount, receiver, amount);

            System.out.println("Transfer successful!");
            System.out.println("Account " + currentAccount.getAccountId() +
                " new balance: $" + money(currentAccount.getBalance()));
            System.out.println("Account " + receiver.getAccountId() +
                " new balance: $" + money(receiver.getBalance()));

        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    public void currentBalance() {
        System.out.println("Your current balance is $" + money(currentAccount.getBalance()));
    }

    // Lets the customer choose the balance they want to be warned about going below
    public void setLowBalanceWarning() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());

        if (currentAccount.hasLowBalanceWarning()) {
            System.out.println("Your low-balance warning is $" +
                money(currentAccount.getLowBalanceLimit()) + ".");
        } else {
            System.out.println("You do not have a low-balance warning set.");
        }

        System.out.println("You will be warned before a withdrawal or transfer leaves less than this amount.");

        double limit = -1;
        while (limit < 0) {
            System.out.print("Enter the warning amount (0 to turn it off): $");
            limit = input.readDouble();
        }

        currentAccount.setLowBalanceLimit(limit);

        if (currentAccount.hasLowBalanceWarning()) {
            System.out.println("Low-balance warning set to $" + money(limit) +
                " for account " + currentAccount.getAccountId() + ".");
        } else {
            System.out.println("Low-balance warning turned off for account " +
                currentAccount.getAccountId() + ".");
        }
    }

    // ---------- Accounts ----------

    public void makeAdditionalBankAccount() {
        BankAccount newAccount = customer.openAccount();
        System.out.println("Made a new account with ID " + newAccount.getAccountId());
    }

    public void switchBankAccounts() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("Which bank account would you like to switch to?");

        BankAccount selected = chooseOpenAccount(currentAccount, "Enter account ID: ");

        if (selected == null) {
            System.out.println("You have no other open accounts to switch to.");
            return;
        }

        currentAccount = selected;
        System.out.println("Switched to account " + currentAccount.getAccountId());
    }

    public void performCloseAccount() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());

        if (customer.getSize() <= 1) {
            System.out.println("You cannot close your only open account.");
            return;
        }

        if (!askToConfirm("Are you sure you want to close account " +
                currentAccount.getAccountId() + "? (yes/no): ")) {
            System.out.println("Account closure cancelled.");
            return;
        }

        BankAccount closing = currentAccount;
        BankAccount nextAccount;

        // Move any money left in the account so it is not lost
        if (closing.getBalance() > 0) {
            System.out.println("This account still has $" + money(closing.getBalance()) +
                ". Which account should the money be moved to?");

            nextAccount = chooseOpenAccount(closing, "Enter account ID: ");
            double remaining = closing.getBalance();
            customer.transfer(closing, nextAccount, remaining);

            System.out.println("Moved $" + money(remaining) +
                " to account " + nextAccount.getAccountId() + ".");
        } else {
            nextAccount = lastOpenAccountExcept(closing);
        }

        if (customer.closeAccount(closing.getAccountId())) {
            currentAccount = nextAccount;
            System.out.println("Your account has been successfully closed! You are now in account " +
                currentAccount.getAccountId());
        } else {
            System.out.println("Unable to close account.");
        }
    }

    // ---------- History ----------

    public void showTransactionHistory() {
        List<Transaction> history = currentAccount.getTransactionHistory();

        if (history.isEmpty()) {
            System.out.println("No transaction history");
            return;
        }

        for (Transaction t : history) {
            System.out.println(t.getDate() + " | " + t.getType() + " | " +
                symbolFor(t) + money(t.getAmount()));
        }
    }

    public void showAccountHistory() {
        System.out.println("Accounts");
        System.out.println("--------------------------------");

        for (BankAccount b : customer.getAccounts()) {
            System.out.print("Account ID: " + b.getAccountId());
            if (b == currentAccount) {
                System.out.print("   [CURRENT ACCOUNT]");
            }
            System.out.println();
            System.out.println("Balance: $" + money(b.getBalance()));
            if (b.hasLowBalanceWarning()) {
                System.out.println("Low-balance warning: $" + money(b.getLowBalanceLimit()));
            }
            System.out.println(b.getStatus() ? "Status: Active" : "Status: Closed");
            System.out.println();
        }
    }

    public void showCompleteTransactionHistory() {
        System.out.println("Complete Transaction History");
        System.out.println("--------------------------------");

        List<Transaction> allTransactions = new ArrayList<>();
        for (BankAccount account : customer.getAccounts()) {
            allTransactions.addAll(account.getTransactionHistory());
        }

        // Sort transactions by date, newest first, regardless of account
        allTransactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

        printTransactions(allTransactions);
    }

    public void showCompleteBankingHistory() {
        System.out.println("================================");
        System.out.println("BANKING HISTORY");
        System.out.println("================================");

        System.out.println();
        showAccountHistory();

        System.out.println();
        showCompleteTransactionHistory();

        System.out.println("================================");
    }

    public void searchTransactionHistoryByType() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("What type of transaction are you searching for?");
        System.out.println("'1' for Deposit, '2' for Withdrawal, '3' for Interest, '4' for Fee");

        int choice = 0;
        while (choice < 1 || choice > 4) {
            System.out.print("Enter 1, 2, 3 or 4: ");
            choice = input.readInt();
        }

        List<Transaction> types;
        if (choice == 1) {
            types = currentAccount.getType("Deposit");
            System.out.println("Deposits:");
        } else if (choice == 2) {
            types = currentAccount.getType("Withdrawal");
            System.out.println("Withdrawals:");
        } else if (choice == 3) {
            types = currentAccount.getType("Interest");
            System.out.println("Interest payments:");
        } else {
            types = currentAccount.getType("Fee");
            System.out.println("Fees:");
        }

        if (types.isEmpty()) {
            System.out.println("No transactions of this type");
        } else {
            for (Transaction t : types) {
                System.out.println(t.getDate() + " | ID: " + t.getID() + " | $" + money(t.getAmount()));
            }
        }
    }

    // ---------- Helpers ----------

    // Asks for an amount until the user enters one greater than zero
    private double askForAmount(String prompt) {
        double amount = 0;
        while (amount <= 0) {
            System.out.print(prompt);
            amount = input.readDouble();
        }
        return amount;
    }

    // Lists the customer's open accounts (leaving one out) and returns the one
    // the user picks, or null if there are no other open accounts
    private BankAccount chooseOpenAccount(BankAccount excluded, String prompt) {
        List<BankAccount> choices = new ArrayList<>();
        for (BankAccount a : customer.getAccounts()) {
            if (a.getStatus() && a != excluded) {
                choices.add(a);
            }
        }

        if (choices.isEmpty()) {
            return null;
        }

        for (BankAccount a : choices) {
            System.out.print("Account: " + a.getAccountId() + "   ");
        }
        System.out.println();

        while (true) {
            System.out.print(prompt);
            int id = input.readInt();
            for (BankAccount a : choices) {
                if (a.getAccountId() == id) {
                    return a;
                }
            }
            System.out.println("That is not one of the accounts listed.");
        }
    }

    // If taking out this amount would leave less than the account's low-balance
    // warning amount, warns the customer and asks whether to continue.
    // Returns true if the withdrawal or transfer should go ahead.
    private boolean confirmLowBalance(BankAccount account, double amount) {
        if (!account.wouldGoBelowLowBalance(amount)) {
            return true;
        }

        System.out.println("Warning: this would leave $" + money(account.getBalance() - amount) +
            " in account " + account.getAccountId() +
            ", which is below your low-balance warning of $" +
            money(account.getLowBalanceLimit()) + ".");

        return askToConfirm("Do you want to continue? (yes/no): ");
    }

    private boolean askToConfirm(String prompt) {
        System.out.print(prompt);
        return input.readWord().equalsIgnoreCase("yes");
    }

    private BankAccount lastOpenAccountExcept(BankAccount excluded) {
        List<BankAccount> accounts = customer.getAccounts();
        for (int i = accounts.size() - 1; i >= 0; i--) {
            BankAccount a = accounts.get(i);
            if (a.getStatus() && a != excluded) {
                return a;
            }
        }
        return null;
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
        return t.getDate() + " | ID: " + t.getID() + " | " + t.getType() + " | " +
            symbolFor(t) + money(t.getAmount());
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
