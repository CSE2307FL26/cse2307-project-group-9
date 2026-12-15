package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private static final int EXIT_SELECTION = 2;
  	private static final int MAX_SELECTION = 12;

    private BankAccount currentAccount;
    private Customer customer;
    private Scanner keyboardInput;
    private Administrator administrator;

    public MainMenu() {
        this(new Customer());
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
        return login();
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



    public void performCollectFee() {
        System.out.println("\nAvailable bank accounts:");
        for (BankAccount account : customer.getAccounts()) {
            if (account.getStatus()) {
                System.out.printf("Account ID: %d | Balance: $%.2f%n",
                    account.getAccountId(), account.getBalance());
            }
        }
        System.out.print("Enter account ID: ");
        int accountID = keyboardInput.nextInt();
        BankAccount selectedAccount = null;
        for (BankAccount account : customer.getAccounts()) {
            if (account.getAccountId() == accountID && account.getStatus()) {
                selectedAccount = account;
                break;
            }
        }
        if (selectedAccount == null) {
            System.out.println("Active account not found.");
            return;
        }
        System.out.print("Enter fee amount: $");
        if (!keyboardInput.hasNextDouble()) {
            keyboardInput.next();
            System.out.println("Invalid fee amount.");
            return;
        }
        double amount = keyboardInput.nextDouble();
        try {
            administrator.collectFee(selectedAccount, amount);
            System.out.println("Fee collection successful!");
            System.out.printf("New account balance: $%.2f%n", selectedAccount.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Fee collection failed: " + e.getMessage());
        }
    }

    private String transactionSymbol(Transaction t) {
        switch (t.getType()) {
            case "Deposit":
            case "Interest": return "+$";
            case "Withdrawal":
            case "Fee": return "-$";
            default: return "$";
        }
    }

    public void displayAdministratorOptions() {

    System.out.println("\n237 Bank Administrator Menu");

    System.out.println("1. Add interest payment");
    System.out.println("2. Administrator Logout");
    System.out.println("3. Collect account fee");
    System.out.println("4. Freeze bank account");
    System.out.println("5. Unfreeze bank account");
}


    public void displayOptions() {
        System.out.println("Welcome to the 237 Bank App!");
        
        System.out.println("1. Make a deposit");
        System.out.println("2. Logout");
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
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while(selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            if (!keyboardInput.hasNext()) return EXIT_SELECTION;
            if (!keyboardInput.hasNextInt()) {
                keyboardInput.next();
                System.out.println("Enter a valid menu number.");
                continue;
            }
            selection = keyboardInput.nextInt();
        }
        return selection;
    }

    public void processInput(int selection) {
        if ((selection == 1 || selection == 3 || selection == 4 || selection == 5 || selection == 8 || selection == 9 || selection == 11)
                && (currentAccount == null || !currentAccount.getStatus())) {
            System.out.println("No active account selected. Open or switch accounts first.");
            return;
        }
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
            case 10:
                showCompleteBankingHistory();
                break;
            case 11:
                searchTransactionHistoryByType();
                break;
            case 12:
                performChangePassword();
                break;
        }
    }

    public void performDeposit() {

        double depositAmount = -1;
        while(depositAmount < 0) {
            System.out.print("How much would you like to deposit: ");
            depositAmount = keyboardInput.nextDouble();
        }

        try {
            currentAccount.deposit(depositAmount);
        } catch (IllegalArgumentException e) {
            System.out.println("Deposit failed: " + e.getMessage());
            return;
        }

        System.out.println("Deposit successful!");
        System.out.println("New balance: $" + String.format("%.2f", currentAccount.getBalance()));
    }

    // Transaction history functionality
    public void showTransactionHistory() {

        List<Transaction> history = currentAccount.getTransactionHistory();

        if (history.size() == 0) {
            System.out.println("No transaction history");
            return;
        }

        for (Transaction t : history) {

            String symbol = transactionSymbol(t);

            System.out.println(
                t.getDate() + " | " + t.getType() + " | " +
                symbol + String.format("%.2f", t.getAmount())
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
        BankAccount account = customer.openAccount();
        if (currentAccount == null || !currentAccount.getStatus()) currentAccount = account;
        System.out.println("Made a new account with ID " + account.getAccountId());
    }

    // Switch bank accounts
    public void switchBankAccounts() {
        BankAccount account = selectActiveAccount();
        if (account != null) {
            currentAccount = account;
            System.out.println("Switched to account " + account.getAccountId());
        }
    }

    // Transfer functionality
    public void performTransfer() {

        System.out.println(
            "You are currently in bank account " +
            currentAccount.getAccountId()
        );

        System.out.println("Which bank account would you like to transfer to?");

        for (BankAccount a : customer.getAccounts()) {
            if (a.getStatus()) {
                System.out.print("Account: " + a.getAccountId() + "   ");
            }
        } 
        System.out.println();

        BankAccount receiver = selectActiveAccount();
        if (receiver == null) return;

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

                System.out.print(
                    "Your account has been successfully closed!"
                );

                int size = customer.getAccounts().size() - 1;
                while (size >= 0) {
                    BankAccount account = customer.getAccounts().get(size);
                    if (account.getStatus()) {
                        currentAccount = account;
                        break;
                    }
                    size--;
                }
                System.out.println(" You are now in account " + currentAccount.getAccountId());

            } else {

                System.out.println("Unable to close account.");
            }

        } else {

            System.out.println("Account closure cancelled.");
        }
    }

    public void showAccountHistory() {
        System.out.println("Accounts");
        System.out.println("--------------------------------");

        for (BankAccount b : customer.getAccounts()) {
            System.out.print("Account ID: " + b.getAccountId());
            if (b.getAccountId() == currentAccount.getAccountId()) {
                System.out.print("   [CURRENT ACCOUNT]");
            } 
            System.out.println();
            System.out.println("Balance: " + b.getBalance());
            boolean status = b.getStatus();
            if (status) {
                System.out.println(b.isFrozen() ? "Status: Frozen" : "Status: Active");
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

        //sort transactions by date, regardless of account 
        allTransactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

        if (allTransactions.size() == 0) {
        System.out.println("No transaction history");
        }

        for (Transaction t : allTransactions) {
        String symbol = transactionSymbol(t);
        System.out.println(t.getDate() + " | ID: " + t.getID() + " | " + t.getType() + " | " + symbol + String.format("%.2f", t.getAmount()));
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

    public void searchTransactionHistoryByType() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("1. Deposit\n2. Withdrawal\n3. Interest\n4. Fee");
        int choice = getUserSelection(4);
        String[] types = {"Deposit", "Withdrawal", "Interest", "Fee"};
        List<Transaction> history = currentAccount.getType(types[choice - 1]);
        if (history.isEmpty()) {
            System.out.println("No transactions of this type");
        } else {
            for (Transaction t : history) {
                System.out.printf("%s | ID: %d | %s | %s%.2f%n",
                    t.getDate(), t.getID(), t.getType(), transactionSymbol(t), t.getAmount());
            }
        }
    }

    public void createPassword() {
        if (customer.hasPassword()) {
            System.out.println("A password already exists.");
            return;
        }
        while (true) {
            System.out.print("Create a password (at least " + Customer.MIN_PASSWORD_LENGTH + " characters): ");
            if (!keyboardInput.hasNext()) return;
            String password = keyboardInput.next();
            if (Customer.isValidPassword(password)) {
                customer.setPassword(password);
                System.out.println("Password set.");
                return;
            }
            System.out.println("Invalid password. Try again.");
        }
    }
    
    public boolean login() {
        int attempts = 3;
        while (attempts > 0) {
            System.out.print(customer.hasPassword() ? "Enter your password: " : "Enter '#' to create a password: ");
            if (!keyboardInput.hasNext()) return false;
            String attempt = keyboardInput.next();
            if (customer.checkPassword(attempt)) {
                System.out.println("Login successful.");
                return true;
            }
            if (!customer.hasPassword() && attempt.equals("#")) {
                createPassword();
                continue;
            }
            attempts--;
            System.out.println("Incorrect password. Attempts left: " + attempts);
        }
        System.out.println("Login failed.");
        return false;
    }


    // Select an active account (frozen accounts remain active).
    private BankAccount selectActiveAccount() {
        boolean found = false;
        for (BankAccount account : customer.getAccounts()) {
            if (account.getStatus()) {
                found = true;
                System.out.printf("Account ID: %d | Balance: $%.2f | Status: %s%n",
                    account.getAccountId(), account.getBalance(), account.isFrozen() ? "Frozen" : "Active");
            }
        }
        if (!found) {
            System.out.println("No active accounts.");
            return null;
        }
        System.out.print("Enter account ID: ");
        if (!keyboardInput.hasNextInt()) {
            if (keyboardInput.hasNext()) keyboardInput.next();
            System.out.println("Invalid account ID.");
            return null;
        }
        int id = keyboardInput.nextInt();
        for (BankAccount account : customer.getAccounts()) {
            if (account.getAccountId() == id && account.getStatus()) return account;
        }
        System.out.println("Active account not found.");
        return null;
    }

    public void performFreezeAccount() {
        BankAccount account = selectActiveAccount();
        if (account == null) return;
        if (account.isFrozen()) {
            System.out.println("Account is already frozen.");
            return;
        }
        try {
            administrator.freezeAccount(account);
            System.out.println("Account successfully frozen!");
        } catch (IllegalArgumentException e) {
            System.out.println("Unable to freeze account: " + e.getMessage());
        }
    }

    public void performUnfreezeAccount() {
        BankAccount account = selectActiveAccount();
        if (account == null) return;
        if (!account.isFrozen()) {
            System.out.println("Account is not frozen.");
            return;
        }
        try {
            administrator.unfreezeAccount(account);
            System.out.println("Account successfully unfrozen!");
        } catch (IllegalArgumentException e) {
            System.out.println("Unable to unfreeze account: " + e.getMessage());
        }
    }

    public void performChangePassword() {
        System.out.print("Enter your current password: ");
        String currentPassword = keyboardInput.next();
        if (!customer.checkPassword(currentPassword)) {
            System.out.println("Incorrect current password.");
            return;
        }
        System.out.print("Enter your new password: ");
        String newPassword = keyboardInput.next();
        System.out.print("Confirm your new password: ");
        String confirmation = keyboardInput.next();
        if (!newPassword.equals(confirmation)) {
            System.out.println("Passwords do not match.");
            return;
        }
        if (customer.changePassword(currentPassword, newPassword)) {
            System.out.println("Password successfully changed!");
        } else {
            System.out.println("Invalid new password. Minimum length: " + Customer.MIN_PASSWORD_LENGTH);
        }
    }

   public void run() {

    boolean running = true;

    while (running) {

        System.out.println("\nWelcome to 237 Bank!");
        System.out.println("1. Customer Login");
        System.out.println("2. Administrator Login");
        System.out.println("3. Exit Application");

        int loginSelection = getUserSelection(3);

        switch (loginSelection) {

            case 1:
                if (customerLogin()) {
                    runCustomerMenu();
                }
                break;

            case 2:
                if (administratorLogin()) {
                    runAdministratorMenu();
                }
                break;

            case 3:
                running = false;
                System.out.println("Thank you for using 237 Bank!");
                break;
        }
    }
}

public void runCustomerMenu() {

    int selection = -1;

    while (selection != EXIT_SELECTION) {

        displayOptions();

        selection = getUserSelection(MAX_SELECTION);

        if (selection == EXIT_SELECTION) {

            System.out.println("Customer logged out.");

        } else {

            processInput(selection);
        }
    }
}

public void runAdministratorMenu() {

    int selection = -1;

    while (selection != EXIT_SELECTION) {

        displayAdministratorOptions();

        selection = getUserSelection(5);

        switch (selection) {

            case 1:
                performAddInterest();
                break;

            case 2:
                System.out.println("Administrator logged out.");
                break;

            case 3:
                performCollectFee();
                break;

            case 4:
                performFreezeAccount();
                break;

            case 5:
                performUnfreezeAccount();
                break;
        }
    }
}

    public static void main(String[] args) {
        new MainMenu().run();
    }
}
