package main;

import java.util.Scanner;

public class MainMenu {

    private static final int LOGOUT_SELECTION = 2;
    private static final int MAX_SELECTION = 11;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private Customer customer;
    private List<Customer> customers;
    private Scanner keyboardInput;
    private PasswordManager passwordManager;
    private AccountActions actions;

    public MainMenu() {
        this.customer = new Customer();
        this.keyboardInput = new Scanner(System.in);
        this.passwordManager = new PasswordManager();
        this.actions = new AccountActions(customer, keyboardInput);
    }

    public boolean startMenu() {
        System.out.println("1. Log in");
        System.out.println("2. Create a new account");
        if (getUserSelection(2) == 2) {
            createLogin();
        }
        return login();
    }

    public boolean login() {
        System.out.print("Enter your customer ID: ");
        String id = keyboardInput.next();
        int attempts = 3;
        while (attempts > 0) {
            System.out.print("Enter your password: ");
            if (passwordManager.checkLogin(id, keyboardInput.next())) {
                System.out.println("Login successful.");
                return true;
            }
            attempts--;
            System.out.println("Incorrect ID or password. Attempts left: " + attempts);
    private Administrator administrator;

    public MainMenu() {
        this(new Customer("customer1", "password123"));
    } //default customer login

    public MainMenu(Customer customer) {
        this(customer, new Scanner(System.in));
    }

    // Lets tests supply their own input instead of the keyboard
    public MainMenu(Customer customer, Scanner keyboardInput) {

        // The bank starts with the customer passed into the constructor
        this.customers = new ArrayList<>();
        this.customers.add(customer);

        this.customer = customer;
        this.administrator = new Administrator("admin1", "admin123");

        this.keyboardInput = keyboardInput;
        this.currentAccount = customer.getAccounts().get(0);
    }

    // ---------- Input helpers ----------

    // Stops the app cleanly if the input ends (for example, piped input)
    private void requireInput() {
        if (!keyboardInput.hasNext()) {
            System.out.println("\nNo more input. Goodbye!");
            System.exit(0);
        }
    }

    // Reads one word of text
    private String readWord() {
        requireInput();
        return keyboardInput.next();
    }

    // Reads a whole number, asking again if the user types something else
    private int readInt() {
        while (true) {
            requireInput();
            if (keyboardInput.hasNextInt()) {
                return keyboardInput.nextInt();
            }
            keyboardInput.next();
            System.out.print("Please enter a whole number: ");
        }
    }

    // Reads a number, asking again if the user types something else
    private double readDouble() {
        while (true) {
            requireInput();
            if (keyboardInput.hasNextDouble()) {
                return keyboardInput.nextDouble();
            }
            keyboardInput.next();
            System.out.print("Please enter a number: ");
        }
    }

    // Lists the open accounts of a customer, optionally leaving one out,
    // and returns the one the user picks (or null if there are none to pick)
    private BankAccount selectOpenAccount(Customer owner, BankAccount excluded, String prompt) {

        List<BankAccount> choices = new ArrayList<>();
        for (BankAccount a : owner.getAccounts()) {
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
            int id = readInt();
            for (BankAccount a : choices) {
                if (a.getAccountId() == id) {
                    return a;
                }
            }
            System.out.println("That is not one of the accounts listed.");
        }
    }

    // Returns the customer with this username, or null if there is none
    public Customer findCustomer(String username) {
        for (Customer c : customers) {
            if (c.getUsername() != null && c.getUsername().equals(username)) {
                return c;
            }
        }
        return null;
    }

    // Returns the customer's first open account
    private BankAccount firstOpenAccount(Customer owner) {
        for (BankAccount a : owner.getAccounts()) {
            if (a.getStatus()) {
                return a;
            }
        }
        return null;
    }

    // ---------- Login and account creation ----------

    // Customer login functionality
    public boolean customerLogin() {

        int attempts = 0;

        while (attempts < 3) {

            System.out.print("Enter username: ");
            String username = readWord();

            System.out.print("Enter password: ");
            String password = readWord();

            Customer found = findCustomer(username);

            if (found != null && found.login(username, password)) {

                customer = found;
                currentAccount = firstOpenAccount(customer);

                System.out.println("Login successful!");
                System.out.println("Welcome to 237 Bank, " + username + "!");

                return true;
            }

            System.out.println("Incorrect username or password.");
            attempts++;
        }

        System.out.println("Too many failed login attempts.");

        return false;
    }

    // Creates a new customer with their own username and password
    public Customer createCustomerAccount() {

        String username;
        while (true) {
            System.out.print("Choose a username: ");
            username = readWord();
            if (findCustomer(username) == null) {
                break;
            }
            System.out.println("That username is already taken.");
        }

        String password = "";
        while (password.length() < MIN_PASSWORD_LENGTH) {
            System.out.print("Create a password (at least " + MIN_PASSWORD_LENGTH + " characters): ");
            password = readWord();
        }

        Customer newCustomer = new Customer(username, password);
        customers.add(newCustomer);

        System.out.println("Account created! Please log in as " + username + ".");

        return newCustomer;
    }

    // Administrator login functionality
    public boolean administratorLogin() {

        int attempts = 0;

        while (attempts < 3) {

            System.out.print("Enter administrator username: ");
            String username = readWord();

            System.out.print("Enter administrator password: ");
            String password = readWord();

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

    public void createLogin() {
        String id = askForNewId();
        String pw = askForNewPassword();
        passwordManager.addPassword(id, pw);
        System.out.println("Account created! Please log in.");
    }

    private String askForNewId() {
        System.out.print("Choose a login ID: ");
        String id = keyboardInput.next();
        while (passwordManager.accountExists(id)) {
            System.out.print("That ID is taken. Try another: ");
            id = keyboardInput.next();
        }
        return id;
    }

    private String askForNewPassword() {
        String pw = "";
        while (pw.length() < 4) {
            System.out.print("Create a password (at least 4 characters): ");
            pw = keyboardInput.next();
        }
        return pw;
    }


    public void performAddInterest() {

        // Ask which customer the interest is for
        System.out.print("\nEnter the customer's username: ");
        Customer owner = findCustomer(readWord());

        if (owner == null) {
            System.out.println("Customer not found.");
            return;
        }

        // Display that customer's open accounts
        System.out.println("\nOpen bank accounts:");

        for (BankAccount account : owner.getAccounts()) {
            if (account.getStatus()) {
                System.out.println(
                    "Account ID: " + account.getAccountId() +
                    " | Balance: $" + String.format("%.2f", account.getBalance())
                );
            }
        }

        // Ask administrator which account to select
        System.out.print("\nEnter account ID: ");

        int accountID = readInt();

        // Find the selected account (closed accounts cannot receive interest)
        BankAccount selectedAccount = null;

        for (BankAccount account : owner.getAccounts()) {

            if (account.getAccountId() == accountID && account.getStatus()) {
                selectedAccount = account;
                break;
            }
        }

        if (selectedAccount == null) {
            System.out.println("Account not found or closed.");
            return;
        }

        // Ask how much interest to add
        System.out.print("Enter interest payment amount: $");

        double amount = readDouble();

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
        System.out.println("2. Log out");
    }

    public void runAdministrator() {

        int selection = -1;

        while (selection != 2) {

            displayAdministratorOptions();

            selection = getUserSelection(2);

            if (selection == 1) {
                performAddInterest();
            } else {
                System.out.println("Logged out of the administrator menu.");
            }
        }
    }

    // ---------- Customer functionality ----------

    public void displayOptions() {
        System.out.println("Welcome to the 237 Bank App!");
        System.out.println();
        System.out.println("237 Bank Menu (account " + currentAccount.getAccountId() + ")");
        System.out.println("1. Make a deposit");
        System.out.println("2. Log out");
        System.out.println("3. See Transaction History");
        System.out.println("4. Make a withdrawal");
        System.out.println("5. Check current balance");
        System.out.println("6. Make an additional bank account");
        System.out.println("7. Switch Bank Accounts");
        System.out.println("8. Close account");
        System.out.println("9. Transfer money");
        System.out.println("10. View complete bank history");
        System.out.println("11. Search Transaction History by Type");
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = readInt();
        }
        return selection;
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1:  actions.performDeposit(); break;
            case 2:  System.out.println("Thank you for using 237 Bank!"); break;
            case 3:  actions.showTransactionHistory(); break;
            case 4:  actions.performWithdraw(); break;
            case 5:  actions.currentBalance(); break;
            case 6:  actions.makeAdditionalBankAccount(); break;
            case 7:  actions.switchBankAccounts(); break;
            case 8:  actions.performCloseAccount(); break;
            case 9:  actions.performTransfer(); break;
            case 10: actions.showCompleteBankingHistory(); break;
            case 11: actions.searchTransactionHistoryByType(); break;
        }
    }

    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            case 1:
                performDeposit();
                break;

            case 2:
                System.out.println("You have been logged out.");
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

            case 10:
                showCompleteBankingHistory();
                break;

            case 11:
                searchTransactionHistoryByType();
                break;
        }
    }

    public void performDeposit() {

        double depositAmount = 0;
        while (depositAmount <= 0) {
            System.out.print("How much would you like to deposit: ");
            depositAmount = readDouble();
        }

        currentAccount.deposit(depositAmount);

        System.out.println("Deposit successful!");
        System.out.println("New balance: $" + String.format("%.2f", currentAccount.getBalance()));
    }

    // "+$" for money in, "-$" for money out
    private String symbolFor(Transaction t) {
        if (t.getType().equals("Withdrawal")) {
            return "-$";
        }
        return "+$";
    }

    // Transaction history functionality
    public void showTransactionHistory() {

        List<Transaction> history = currentAccount.getTransactionHistory();

        if (history.size() == 0) {
            System.out.println("No transaction history");
            return;
        }

        for (Transaction t : history) {
            System.out.println(
                t.getDate() + " | " + t.getType() + " | " +
                symbolFor(t) + String.format("%.2f", t.getAmount())
            );
        }
    }

    // Check current balance
    public void currentBalance() {

        double balance = currentAccount.getBalance();

        System.out.println("Your current balance is $" + String.format("%.2f", balance));
    }

    // Open additional bank account
    public void makeAdditionalBankAccount() {

        BankAccount newAccount = customer.openAccount();

        System.out.println("Made a new account with ID " + newAccount.getAccountId());
    }

    // Switch bank accounts
    public void switchBankAccounts() {

        System.out.println(
            "You are currently in bank account " +
            currentAccount.getAccountId()
        );

        System.out.println("Which bank account would you like to switch to?");

        BankAccount selected = selectOpenAccount(customer, currentAccount, "Enter account ID: ");

        if (selected == null) {
            System.out.println("You have no other open accounts to switch to.");
            return;
        }

        currentAccount = selected;

        System.out.println("Switched to account " + currentAccount.getAccountId());
    }

    // Transfer functionality
    public void performTransfer() {

        System.out.println(
            "You are currently in bank account " +
            currentAccount.getAccountId()
        );

        System.out.println("Which bank account would you like to transfer to?");

        BankAccount receiver = selectOpenAccount(customer, currentAccount,
            "Enter account ID for account you want to transfer money to: ");

        if (receiver == null) {
            System.out.println("You need another open account to transfer to.");
            return;
        }

        System.out.print("Enter the amount to transfer: ");

        double amount = readDouble();

        try {

            customer.transfer(currentAccount, receiver, amount);

            System.out.println("Transfer successful!");

            System.out.println(
                "Account " + currentAccount.getAccountId() +
                " new balance: $" + String.format("%.2f", currentAccount.getBalance())
            );

            System.out.println(
                "Account " + receiver.getAccountId() +
                " new balance: $" + String.format("%.2f", receiver.getBalance())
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

        if (customer.getSize() <= 1) {
            System.out.println("You cannot close your only open account.");
            return;
        }

        System.out.print(
            "Are you sure you want to close account " +
            currentAccount.getAccountId() + "? (yes/no): "
        );

        String confirmation = readWord();

        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Account closure cancelled.");
            return;
        }

        BankAccount closing = currentAccount;
        BankAccount nextAccount;

        // Move any money left in the account so it is not lost
        if (closing.getBalance() > 0) {

            System.out.println(
                "This account still has $" + String.format("%.2f", closing.getBalance()) +
                ". Which account should the money be moved to?"
            );

            nextAccount = selectOpenAccount(customer, closing, "Enter account ID: ");
            double remaining = closing.getBalance();
            customer.transfer(closing, nextAccount, remaining);

            System.out.println(
                "Moved $" + String.format("%.2f", remaining) +
                " to account " + nextAccount.getAccountId() + "."
            );

        } else {

            nextAccount = null;
            for (BankAccount a : customer.getAccounts()) {
                if (a.getStatus() && a != closing) {
                    nextAccount = a;
                }
            }
        }

        if (customer.closeAccount(closing.getAccountId())) {

            currentAccount = nextAccount;

            System.out.println(
                "Your account has been successfully closed! You are now in account " +
                currentAccount.getAccountId()
            );

        } else {

            System.out.println("Unable to close account.");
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
            System.out.println("Balance: $" + String.format("%.2f", b.getBalance()));
            if (b.getStatus()) {
                System.out.println("Status: Active");
            } else {
                System.out.println("Status: Closed");
            }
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

        // Sort transactions by date, regardless of account
        allTransactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

        if (allTransactions.size() == 0) {
            System.out.println("No transaction history");
        }

        for (Transaction t : allTransactions) {
            System.out.println(
                t.getDate() + " | ID: " + t.getID() + " | " + t.getType() + " | " +
                symbolFor(t) + String.format("%.2f", t.getAmount())
            );
        }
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

    // Withdrawal functionality
    public void performWithdraw() {

        double withdrawAmount = 0;

        while (withdrawAmount <= 0) {

            System.out.print("How much would you like to withdraw? ");
            withdrawAmount = readDouble();
        }

        try {

            currentAccount.withdraw(withdrawAmount);

            System.out.println("Withdrawal successful.");
            System.out.println("New balance: $" + String.format("%.2f", currentAccount.getBalance()));

        } catch (IllegalArgumentException e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    public void searchTransactionHistoryByType() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("What type of transaction are you searching for?");
        System.out.println("'1' for Deposit, '2' for Withdrawal, '3' for Interest");

        int choice = 0;
        while (choice < 1 || choice > 3) {
            System.out.print("Enter 1, 2 or 3: ");
            choice = readInt();
        }

        List<Transaction> types;
        if (choice == 1) {
            types = currentAccount.getType("Deposit");
            System.out.println("Deposits:");
        } else if (choice == 2) {
            types = currentAccount.getType("Withdrawal");
            System.out.println("Withdrawals:");
        } else {
            types = currentAccount.getType("Interest");
            System.out.println("Interest payments:");
        }

        if (types.isEmpty()) {
            System.out.println("No transactions of this type");
        } else {
            for (Transaction t : types) {
                System.out.println(t.getDate() + " | ID: " + t.getID() + " | $" + String.format("%.2f", t.getAmount()));
            }
        }
    }

    public void runCustomer() {
        int selection = -1;
        while (selection != LOGOUT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
    }

    // ---------- Run banking application ----------

    public void run() {

        int loginSelection = -1;

        // Keep returning to the start menu after each log out until the user exits
        while (loginSelection != 4) {

            System.out.println("\nWelcome to 237 Bank!");
            System.out.println("1. Customer Login");
            System.out.println("2. Administrator Login");
            System.out.println("3. Create a new customer account");
            System.out.println("4. Exit the app");

            loginSelection = getUserSelection(4);

            if (loginSelection == 3) {
                // After creating an account, the new customer logs in
                createCustomerAccount();
                if (customerLogin()) {
                    runCustomer();
                }
            } else if (loginSelection == 1) {
                if (customerLogin()) {
                    runCustomer();
                }
            } else if (loginSelection == 2) {
                if (administratorLogin()) {
                    runAdministrator();
                }
            } else {
                System.out.println("Thank you for using 237 Bank!");
            }
        }
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        if (bankApp.startMenu()) {
            bankApp.run();
        } else {
            System.out.println("Too many failed attempts. Goodbye.");
        }
    }
}
        bankApp.run();
    }

}
