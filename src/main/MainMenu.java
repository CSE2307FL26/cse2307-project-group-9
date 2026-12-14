package main;

import java.util.Scanner;

public class MainMenu {

    private static final int EXIT_SELECTION = 2;
    private static final int MAX_SELECTION = 13;


    private Customer customer;
    private Scanner keyboardInput;
    private PasswordManager passwordManager;
    private AccountActions actions;
    private String loggedInId;
    private SettingsMenu settingsMenu;

  public MainMenu() {
    this.customer = new Customer();
    this.keyboardInput = new Scanner(System.in);
    this.passwordManager = new PasswordManager();
    this.actions = new AccountActions(customer, keyboardInput);
    this.settingsMenu = new SettingsMenu(passwordManager, keyboardInput);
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
            loggedInId = id;
            System.out.println("Login successful.");
            return true;
        }
        attempts--;
        System.out.println("Incorrect ID or password. Attempts left: " + attempts);
    }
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

    public void displayOptions() {
        System.out.println("Welcome to the 237 Bank App!");
        System.out.println("1. Make a deposit");
        System.out.println("2. Exit the app");
        System.out.println("3. See Transaction History");
        System.out.println("4. Make a withdrawal");
        System.out.println("5. Check current balance");
        System.out.println("6. Make an additional bank account");
        System.out.println("7. Switch Bank Accounts");
        System.out.println("8. Close account");
        System.out.println("9. Transfer money");
        System.out.println("10. View complete bank history");
        System.out.println("11. Search Transaction History by Type");
        System.out.println("12. Change password");
        System.out.println("13. Change username");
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
            case 12: settingsMenu.changePassword(loggedInId); break;
            case 13: loggedInId = settingsMenu.changeUsername(loggedInId); break;
        }
    }

    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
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