package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Shows the menus and handles logging in, creating customers and the
// administrator. What a logged-in customer does is handled by AccountActions,
// saved logins by PasswordManager and reading input by InputReader.
public class MainMenu {

    private static final int LOGOUT_SELECTION = 2;
    private static final int MAX_SELECTION = 14;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private List<Customer> customers;
    private AccountActions actions;          // the logged-in customer's actions
    private InputReader input;
    private PasswordManager passwordManager;
    private Administrator administrator;
    private SettingsMenu settingsMenu;       // change password and username

    public MainMenu() {
        this(new Customer("customer1", "password123"));
    } //default customer login

    public MainMenu(Customer customer) {
        this(customer, new Scanner(System.in), new PasswordManager());
    }

    // Lets tests supply their own input. Logins are kept in memory only,
    // so tests never change passwords.txt
    public MainMenu(Customer customer, Scanner keyboardInput) {
        this(customer, keyboardInput, new PasswordManager(null));
    }

    public MainMenu(Customer customer, Scanner keyboardInput, PasswordManager passwordManager) {

        // The bank starts with the customer passed into the constructor
        this.customers = new ArrayList<>();
        this.customers.add(customer);

        this.input = new InputReader(keyboardInput);
        this.passwordManager = passwordManager;
        this.administrator = new Administrator("admin1", "admin123");
        this.settingsMenu = new SettingsMenu(passwordManager, input, customers);

        loadSavedCustomers();
    }

    // Creates a customer for every login saved by PasswordManager
    private void loadSavedCustomers() {
        for (String username : passwordManager.getAllIds()) {
            if (findCustomer(username) == null) {
                customers.add(new Customer(username, passwordManager.getPassword(username)));
            }
        }
    }

    // Returns the customer with this username, or null if there is none
    public final Customer findCustomer(String username) {
        for (Customer c : customers) {
            if (c.getUsername() != null && c.getUsername().equals(username)) {
                return c;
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
            String username = input.readWord();

            System.out.print("Enter password: ");
            String password = input.readWord();

            Customer found = findCustomer(username);

            if (found != null && found.login(username, password)) {

                actions = new AccountActions(found, input);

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
            username = input.readWord();
            if (findCustomer(username) == null) {
                break;
            }
            System.out.println("That username is already taken.");
        }

        String password = "";
        while (password.length() < MIN_PASSWORD_LENGTH) {
            System.out.print("Create a password (at least " + MIN_PASSWORD_LENGTH + " characters): ");
            password = input.readWord();
        }

        Customer newCustomer = new Customer(username, password);
        customers.add(newCustomer);
        passwordManager.addPassword(username, password);

        System.out.println("Account created! Please log in as " + username + ".");

        return newCustomer;
    }

    // Administrator login functionality
    public boolean administratorLogin() {

        int attempts = 0;

        while (attempts < 3) {

            System.out.print("Enter administrator username: ");
            String username = input.readWord();

            System.out.print("Enter administrator password: ");
            String password = input.readWord();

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

    // ---------- Administrator functionality ----------

    // Asks the administrator for a customer and one of their open accounts.
    // Returns null (after saying why) if either cannot be found.
    private BankAccount chooseCustomerAccount() {

        // Ask which customer
        System.out.print("\nEnter the customer's username: ");
        Customer owner = findCustomer(input.readWord());

        if (owner == null) {
            System.out.println("Customer not found.");
            return null;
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

        int accountID = input.readInt();

        // Find the selected account (closed accounts cannot be chosen)
        for (BankAccount account : owner.getAccounts()) {
            if (account.getAccountId() == accountID && account.getStatus()) {
                return account;
            }
        }

        System.out.println("Account not found or closed.");
        return null;
    }

    public void performAddInterest() {

        BankAccount selectedAccount = chooseCustomerAccount();

        if (selectedAccount == null) {
            return;
        }

        // Ask how much interest to add
        System.out.print("Enter interest payment amount: $");

        double amount = input.readDouble();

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

    public void performCollectFee() {

        BankAccount selectedAccount = chooseCustomerAccount();

        if (selectedAccount == null) {
            return;
        }

        // Ask how much the fee is
        System.out.print("Enter fee amount: $");

        double amount = input.readDouble();

        try {

            administrator.collectFee(selectedAccount, amount);

            System.out.println("Fee collection successful!");

            System.out.println(
                "New account balance: $" +
                String.format("%.2f", selectedAccount.getBalance())
            );

        } catch (IllegalArgumentException e) {

            System.out.println("Fee collection failed: " + e.getMessage());
        }
    }

    public void displayAdministratorOptions() {

        System.out.println("\n237 Bank Administrator Menu");

        System.out.println("1. Add interest payment");
        System.out.println("2. Log out");
        System.out.println("3. Collect account fee");
    }

    public void runAdministrator() {

        int selection = -1;

        while (selection != 2) {

            displayAdministratorOptions();

            selection = getUserSelection(3);

            if (selection == 1) {
                performAddInterest();
            } else if (selection == 3) {
                performCollectFee();
            } else {
                System.out.println("Logged out of the administrator menu.");
            }
        }
    }

    // ---------- Customer menu ----------

    public void displayOptions() {
        System.out.println();
        System.out.println("237 Bank Menu (account " + actions.getCurrentAccount().getAccountId() + ")");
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
        System.out.println("12. Set low-balance warning");
        System.out.println("13. Change password");
        System.out.println("14. Change username");
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = input.readInt();
        }
        return selection;
    }

    // Passes the customer's choice to AccountActions
    public void processInput(int selection) {
        switch (selection) {
            case 1:  actions.performDeposit(); break;
            case 2:  System.out.println("You have been logged out."); break;
            case 3:  actions.showTransactionHistory(); break;
            case 4:  actions.performWithdraw(); break;
            case 5:  actions.currentBalance(); break;
            case 6:  actions.makeAdditionalBankAccount(); break;
            case 7:  actions.switchBankAccounts(); break;
            case 8:  actions.performCloseAccount(); break;
            case 9:  actions.performTransfer(); break;
            case 10: actions.showCompleteBankingHistory(); break;
            case 11: actions.searchTransactionHistoryByType(); break;
            case 12: actions.setLowBalanceWarning(); break;
            case 13: settingsMenu.changePassword(actions.getCustomer()); break;
            case 14: settingsMenu.changeUsername(actions.getCustomer()); break;
        }
    }

    public void runCustomer() {
        int selection = -1;
        while (selection != LOGOUT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
        actions = null;   // logged out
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
        bankApp.run();
    }

}
