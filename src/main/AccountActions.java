package main;

import java.util.List;

// The money and account actions a logged-in customer can take from the
// customer menu. MainMenu creates one of these each time a customer logs in.
// Viewing history is handled by HistoryMenu.
public class AccountActions {

    private Customer customer;
    private BankAccount currentAccount;
    private InputReader input;

    public AccountActions(Customer customer, InputReader input) {
        this.customer = customer;
        this.input = input;

        // Each login starts in the customer's first open account
        this.currentAccount = customer.getOpenAccountsExcept(null).get(0);
    }

    public BankAccount getCurrentAccount() {
        return currentAccount;
    }

    public Customer getCustomer() {
        return customer;
    }

    // ---------- Money ----------

    public void performDeposit() {
        double amount = input.readPositiveAmount("How much would you like to deposit: ");
        currentAccount.deposit(amount);

        System.out.println("Deposit successful!");
        System.out.println("New balance: $" + money(currentAccount.getBalance()));
    }

    public void performWithdraw() {
        if (refuseIfFrozen("withdraw money")) {
            return;
        }
        double amount = input.readPositiveAmount("How much would you like to withdraw? ");

        // Warn the customer instead of letting the account go negative
        if (currentAccount.wouldOverdraw(amount)) {
            System.out.println("Warning: this would overdraw your account. Your balance is $" +
                money(currentAccount.getBalance()) + ".");
            System.out.println("Withdrawal cancelled.");
        } else if (!confirmLowBalance(currentAccount, amount)) {
            System.out.println("Withdrawal cancelled.");
        } else {
            currentAccount.withdraw(amount);
            System.out.println("Withdrawal successful.");
            System.out.println("New balance: $" + money(currentAccount.getBalance()));
        }
    }

    public void performTransfer() {
        if (refuseIfFrozen("transfer money out of it")) {
            return;
        }
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("Which bank account would you like to transfer to?");
        BankAccount receiver = chooseOpenAccount(currentAccount,
            "Enter account ID for account you want to transfer money to: ");
        if (receiver == null) {
            System.out.println("You need another open account to transfer to.");
            return;
        }

        System.out.print("Enter the amount to transfer: ");
        transfer(receiver, input.readDouble());
    }

    // Moves the money and prints both new balances, or why it failed
    private void transfer(BankAccount receiver, double amount) {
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
        if (!canCloseCurrentAccount()) {
            return;
        }
        if (!input.readYes("Are you sure you want to close account " +
                currentAccount.getAccountId() + "? (yes/no): ")) {
            System.out.println("Account closure cancelled.");
            return;
        }

        BankAccount closing = currentAccount;
        BankAccount nextAccount = moveMoneyOut(closing);
        customer.closeAccount(closing.getAccountId());
        currentAccount = nextAccount;
        System.out.println("Your account has been successfully closed! You are now in account " +
            currentAccount.getAccountId());
    }

    // An account cannot be closed if it is the only open one or is frozen
    private boolean canCloseCurrentAccount() {
        if (customer.getSize() <= 1) {
            System.out.println("You cannot close your only open account.");
            return false;
        }
        return !refuseIfFrozen("close it");
    }

    // Moves any money left in a closing account so it is not lost.
    // Returns the account the customer should be in afterwards.
    private BankAccount moveMoneyOut(BankAccount closing) {
        if (closing.getBalance() <= 0) {
            List<BankAccount> others = customer.getOpenAccountsExcept(closing);
            return others.get(others.size() - 1);
        }

        System.out.println("This account still has $" + money(closing.getBalance()) +
            ". Which account should the money be moved to?");
        BankAccount nextAccount = chooseOpenAccount(closing, "Enter account ID: ");
        double remaining = closing.getBalance();
        customer.transfer(closing, nextAccount, remaining);

        System.out.println("Moved $" + money(remaining) + " to account " + nextAccount.getAccountId() + ".");
        return nextAccount;
    }

    // ---------- Helpers ----------

    // The administrator can freeze an account. Returns true (after telling
    // the customer) if the current account is frozen.
    private boolean refuseIfFrozen(String action) {
        if (!currentAccount.isFrozen()) {
            return false;
        }
        System.out.println("Account " + currentAccount.getAccountId() +
            " is frozen by the bank, so you cannot " + action + ".");
        return true;
    }

    // Lists the customer's open accounts (leaving one out) and returns the one
    // the user picks, or null if there are no other open accounts
    private BankAccount chooseOpenAccount(BankAccount excluded, String prompt) {
        List<BankAccount> choices = customer.getOpenAccountsExcept(excluded);
        if (choices.isEmpty()) {
            return null;
        }
        printAccountIds(choices);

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

    private void printAccountIds(List<BankAccount> choices) {
        for (BankAccount a : choices) {
            System.out.print("Account: " + a.getAccountId() + "   ");
        }
        System.out.println();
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
        return input.readYes("Do you want to continue? (yes/no): ");
    }

    private String money(double amount) {
        return String.format("%.2f", amount);
    }
}
