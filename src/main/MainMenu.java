
package main;

import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private static final int EXIT_SELECTION = 2;
    private static final int MAX_SELECTION = 9;

    private BankAccount currentAccount;
    private Customer customer;
    private Scanner keyboardInput;
    private Administrator administrator;

    public MainMenu() {
        this(new Customer("customer1", "password123"));
    }

    public MainMenu(Customer customer) {

        // Use the customer passed into the constructor or administrator
        this.customer = customer;
        this.administrator = new Administrator("admin1", "admin123");
        
        this.keyboardInput = new Scanner(System.in);
        this.currentAccount = customer.getAccounts().get(0);
    }

    // Customer login functionality
    public boolean customerLogin() {

        int attempts = 0;

        while (attempts < 3) {

            System.out.print("Enter username: ");
            String username = keyboardInput.next();

            System.out.print("Enter password: ");
            String password = keyboardInput.next();

            if (customer.login(username, password)) {

                System.out.println("Login successful!");
                System.out.println("Welcome to 237 Bank!");

                return true;
            }

            System.out.println("Incorrect username or password.");
            attempts++;
        }

        System.out.println("Too many failed login attempts.");

        return false;
    }

// Administrator login functionality
public boolean administratorLogin() {

    int attempts = 0;

    while (attempts < 3) {

        System.out.print("Enter administrator username: ");
        String username = keyboardInput.next();

        System.out.print("Enter administrator password: ");
        String password = keyboardInput.next();

        if (administrator.login(username, password)) {

            System.out.println("Administrator login successful!");
            System.out.println("Welcome to 237 Bank Administration!");

            return true;
        }

        System.out.println("Incorrect username or password.");
        attempts++;
    }

    System.out.println("Too many failed login attempts.");

    return false;
}


public void performAddInterest() {

    // Display available customer accounts
    System.out.println("\nAvailable bank accounts:");

    for (BankAccount account : customer.getAccounts()) {

        System.out.println(
            "Account ID: " + account.getAccountId() +
            " | Balance: $" + String.format("%.2f", account.getBalance())
        );
    }

    // Ask administrator which account to select
    System.out.print("\nEnter account ID: ");

    int accountID = keyboardInput.nextInt();

    // Find the selected account
    BankAccount selectedAccount = null;

    for (BankAccount account : customer.getAccounts()) {

        if (account.getAccountId() == accountID) {
            selectedAccount = account;
            break;
        }
    }

    if (selectedAccount == null) {
        System.out.println("Account not found.");
        return;
    }

    // Ask how much interest to add
    System.out.print("Enter interest payment amount: $");

    double amount = keyboardInput.nextDouble();

    try {

        administrator.addInterest(selectedAccount, amount);

        System.out.println("Interest payment successful!");

        System.out.println(
            "New account balance: $" +
            String.format("%.2f", selectedAccount.getBalance())
        );

    } catch (IllegalArgumentException e) {

        System.out.println(
            "Interest payment failed: " + e.getMessage()
        );
    }
}



public void displayAdministratorOptions() {

    System.out.println("\n237 Bank Administrator Menu");

    System.out.println("1. Add interest payment");
    System.out.println("2. Exit administrator menu");
}


    public void displayOptions() {

        System.out.println("\nWelcome to the 237 Bank App!");

        System.out.println("1. Make a deposit");
        System.out.println("2. Exit the app");
        System.out.println("3. See Transaction History");
        System.out.println("4. Make a withdrawal");
        System.out.println("5. Check current balance");
        System.out.println("6. Make an additional bank account");
        System.out.println("7. Switch Bank Accounts");
        System.out.println("8. Close account");
        System.out.println("9. Transfer money");
    }

    public int getUserSelection(int max) {

        int selection = -1;

        while (selection < 1 || selection > max) {

            System.out.print("Please make a selection: ");

            selection = keyboardInput.nextInt();
        }

        return selection;
    }

    public void processInput(int selection) {

        switch (selection) {

            case 1:
                performDeposit();
                break;

            case 2:
                System.out.println("Thank you for using 237 Bank!");
                break;

            case 3:
                showTransactionHistory();
                break;

            case 4:
                performWithdraw();
                break;

            case 5:
                currentBalance();
                break;

            case 6:
                makeAdditionalBankAccount();
                break;

            case 7:
                switchBankAccounts();
                break;

            case 8:
                performCloseAccount();
                break;

            case 9:
                performTransfer();
                break;
        }
    }

    // Deposit functionality
    public void performDeposit() {

        double depositAmount = -1;

        while (depositAmount <= 0) {

            System.out.print("How much would you like to deposit: ");
            depositAmount = keyboardInput.nextDouble();
        }

        currentAccount.deposit(depositAmount);

        System.out.println("Deposit successful!");
        System.out.println("New balance: $" + String.format("%.2f", currentAccount.getBalance()));
    }

    // Transaction history functionality
    public void showTransactionHistory() {

        List<Transaction> history = currentAccount.getTransactionHistory();

        if (history.size() == 0) {
            System.out.println("No transaction history");
        }

        for (Transaction t : history) {

            String symbol = "";

            if (t.getType().equals("Deposit")) {
                symbol = "+$";
            } else if (t.getType().equals("Withdrawal")) {
                symbol = "-$";
            }

            System.out.println(
                t.getDate() + " | " + t.getType() + " | " +
                symbol + t.getAmount()
            );
        }
    }

    // Check current balance
    public void currentBalance() {

        double balance = currentAccount.getBalance();

        System.out.print("Your current balance is " + balance);
    }

    // Open additional bank account
    public void makeAdditionalBankAccount() {

        customer.openAccount();

        System.out.println(
            "Made a new account with ID " +
            customer.getAccounts().get(customer.getSize() - 1).getAccountId()
        );
    }

    // Switch bank accounts
    public void switchBankAccounts() {

        System.out.println(
            "You are currently in bank account " +
            currentAccount.getAccountId()
        );

        System.out.println("Which bank account would you like to switch to?");

        for (BankAccount a : customer.getAccounts()) {
            System.out.print("Account: " + a.getAccountId() + "   ");
        }

        System.out.println();

        int selection = -1;

        while (selection < 0 || selection >= customer.getAccounts().size()) {

            System.out.print("Enter account ID: ");
            selection = keyboardInput.nextInt();
        }

        currentAccount = customer.getAccounts().get(selection);

        System.out.println("Switched to account " + currentAccount.getAccountId());
    }

    // Transfer functionality
    public void performTransfer() {

        System.out.println(
            "You are currently in bank account " +
            currentAccount.getAccountId()
        );

        System.out.println("Which bank account would you like to transfer to?");

        for (BankAccount a : customer.getAccounts()) {
            System.out.print("Account: " + a.getAccountId() + "   ");
        }

        System.out.println();

        int selection = -1;

        while (selection < 0 || selection >= customer.getAccounts().size()) {

            System.out.print(
                "Enter account ID for account you want to transfer money to: "
            );

            selection = keyboardInput.nextInt();
        }

        BankAccount receiver = customer.getAccounts().get(selection);

        if (currentAccount == null) {
            System.out.println("Recipient account does not exist.");
            return;
        }

        System.out.print("Enter the amount to transfer: ");

        double amount = keyboardInput.nextDouble();

        try {

            customer.transfer(currentAccount, receiver, amount);

            System.out.println("Transfer successful!");

            System.out.println(
                "Account " + currentAccount.getAccountId() +
                " new balance: $" + currentAccount.getBalance()
            );

            System.out.println(
                "Account " + receiver.getAccountId() +
                " new balance: $" + receiver.getBalance()
            );

        } catch (IllegalArgumentException e) {

            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    // Close account functionality
    public void performCloseAccount() {

        System.out.println(
            "You are currently in bank account " +
            currentAccount.getAccountId()
        );

        if (customer.getSize() == 0) {
            System.out.println("No more accounts to close.");
            return;
        }

        System.out.print(
            "Are you sure you want to close account " +
            currentAccount.getAccountId() + "? (yes/no): "
        );

        String confirmation = keyboardInput.next();

        if (confirmation.equalsIgnoreCase("yes")) {

            boolean result = customer.closeAccount(
                currentAccount.getAccountId()
            );

            if (result) {

                System.out.println(
                    "Your account has been successfully closed!"
                );

            } else {

                System.out.println("Unable to close account.");
            }

        } else {

            System.out.println("Account closure cancelled.");
        }
    }

    // Withdrawal functionality
    public void performWithdraw() {

        double withdrawAmount = -1;

        while (withdrawAmount < 0) {

            System.out.print("How much would you like to withdraw? ");
            withdrawAmount = keyboardInput.nextDouble();
        }

        try {

            currentAccount.withdraw(withdrawAmount);

            System.out.println("Withdrawal successful.");

        } catch (IllegalArgumentException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

// Run banking application    
public void run() {

    System.out.println("\nWelcome to 237 Bank!");

    System.out.println("1. Customer Login");
    System.out.println("2. Administrator Login");

    System.out.print("Please select your login type: ");

    int loginSelection = keyboardInput.nextInt();

    // Customer login
    if (loginSelection == 1) {

        if (!customerLogin()) {
            return;
        }

        int selection = -1;

        while (selection != EXIT_SELECTION) {

            displayOptions();

            selection = getUserSelection(MAX_SELECTION);

            processInput(selection);
        }

    }

    // Administrator login
    else if (loginSelection == 2) {

        if (!administratorLogin()) {
            return;
        }

        int selection = -1;

        while (selection != 2) {

            displayAdministratorOptions();

            selection = getUserSelection(2);

            if (selection == 1) {
                performAddInterest();
            }

            else if (selection == 2) {
                System.out.println(
                    "Exiting administrator menu."
                );
            }
        }

    }

    else {
        System.out.println("Invalid login selection.");
    }
}


    public static void main(String[] args) {

        MainMenu bankApp = new MainMenu();

        bankApp.run();
    }
}
