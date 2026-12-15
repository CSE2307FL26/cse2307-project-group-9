package main;

import java.util.Scanner;

// Shows the start menu and the customer menu, and passes each choice to the
// class that handles it:
//   LoginMenu         - customer login and creating customer accounts
//   AdministratorMenu - administrator login, interest payments and fees
//   AccountActions    - deposits, withdrawals, transfers and accounts
//   HistoryMenu       - account and transaction history
//   SettingsMenu      - changing password, username and low-balance warning
public class MainMenu {

    private static final int EXIT_SELECTION = 4;
    private static final int LOGOUT_SELECTION = 2;
    private static final int MAX_SELECTION = 14;

    private Bank bank;
    private InputReader input;
    private LoginMenu loginMenu;
    private AdministratorMenu administratorMenu;
    private SettingsMenu settingsMenu;
    private AccountActions actions;   // the logged-in customer's actions
    private HistoryMenu history;      // the logged-in customer's history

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
        this.bank = new Bank(customer, passwordManager);
        this.input = new InputReader(keyboardInput);
        this.loginMenu = new LoginMenu(bank, input);
        this.administratorMenu = new AdministratorMenu(
            new Administrator("admin1", "admin123"), bank, input);
        this.settingsMenu = new SettingsMenu(passwordManager, input, bank.getCustomers());
    }

    // Returns the customer with this username, or null if there is none
    public Customer findCustomer(String username) {
        return bank.findCustomer(username);
    }

    // Returns true if a customer logged in, and sets up their menu
    public boolean customerLogin() {
        Customer customer = loginMenu.customerLogin();
        if (customer == null) {
            return false;
        }
        actions = new AccountActions(customer, input);
        history = new HistoryMenu(customer, input);
        return true;
    }

    public Customer createCustomerAccount() {
        return loginMenu.createCustomerAccount();
    }

    // ---------- Start menu ----------

    public void displayStartMenu() {
        System.out.println("\nWelcome to 237 Bank!");
        System.out.println("1. Customer Login");
        System.out.println("2. Administrator Login");
        System.out.println("3. Create a new customer account");
        System.out.println("4. Exit the app");
    }

    // Keeps returning to the start menu after each log out until the user exits
    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            displayStartMenu();
            selection = input.readChoice("Please make a selection: ", EXIT_SELECTION);
            handleStartSelection(selection);
        }
    }

    private void handleStartSelection(int selection) {
        if (selection == 1) {
            loginAndRunCustomer();
        } else if (selection == 2) {
            if (administratorMenu.login()) {
                administratorMenu.run();
            }
        } else if (selection == 3) {
            createCustomerAccount();
            loginAndRunCustomer();   // the new customer logs in
        } else {
            System.out.println("Thank you for using 237 Bank!");
        }
    }

    // Shows the customer menu only if the login succeeded
    private void loginAndRunCustomer() {
        if (customerLogin()) {
            runCustomer();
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

    // Passes the customer's choice to the class that handles it
    public void processInput(int selection) {
        BankAccount current = actions.getCurrentAccount();
        switch (selection) {
            case 1:  actions.performDeposit(); break;
            case 2:  System.out.println("You have been logged out."); break;
            case 3:  history.showTransactionHistory(current); break;
            case 4:  actions.performWithdraw(); break;
            case 5:  actions.currentBalance(); break;
            case 6:  actions.makeAdditionalBankAccount(); break;
            case 7:  actions.switchBankAccounts(); break;
            case 8:  actions.performCloseAccount(); break;
            case 9:  actions.performTransfer(); break;
            case 10: history.showCompleteBankingHistory(current); break;
            case 11: history.searchTransactionHistoryByType(current); break;
            case 12: settingsMenu.setLowBalanceWarning(current); break;
            case 13: settingsMenu.changePassword(actions.getCustomer()); break;
            case 14: settingsMenu.changeUsername(actions.getCustomer()); break;
        }
    }

    public void runCustomer() {
        int selection = -1;
        while (selection != LOGOUT_SELECTION) {
            displayOptions();
            selection = input.readChoice("Please make a selection: ", MAX_SELECTION);
            processInput(selection);
        }
        actions = null;   // logged out
        history = null;
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }
}
