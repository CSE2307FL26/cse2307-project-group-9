package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainMenu {

    private static final int EXIT_SELECTION = 2;
	private static final int MAX_SELECTION = 11;

    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final String CREATE_PASSWORD_COMMAND = "#";

    private BankAccount currentAccount;
    private Customer customer;
    private Scanner keyboardInput;

    public MainMenu() {
        this(new Customer(), new Scanner(System.in));
    }
    
    public MainMenu(Customer customer, Scanner keyboardInput) {

        this.customer = customer;
        this.keyboardInput = keyboardInput;
        this.currentAccount = customer.getAccounts().get(0);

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
    }

    public int getUserSelection(int max) {
        int selection = -1;
        while(selection < 1 || selection > max) {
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
            case 10:
                showCompleteBankingHistory();
                break;
            case 11:
                searchTransactionHistoryByType();
        }
    }

    public void performDeposit() {

        double depositAmount = -1;
        while(depositAmount < 0) {
            System.out.print("How much would you like to deposit: ");
            depositAmount = keyboardInput.nextDouble();
        }
        currentAccount.deposit(depositAmount);
    }

    public void showTransactionHistory() {
        List<Transaction> history = currentAccount.getTransactionHistory();

        if (history.size() == 0) {
            System.out.println("No transaction history");
            return;
        }

        for (Transaction t : history) {
            String symbol = "";
            if (t.getType().equals("Deposit")) {
                symbol = "+$";
            } else if (t.getType().equals("Withdrawal")) {
                symbol = "-$";
            }
            System.out.println(t.getDate() + " | " + t.getType() + " | " + symbol + t.getAmount());
        }
    }

     public void currentBalance() {

        double balance = currentAccount.getBalance();
        System.out.print("Your current balance is " + balance);

    }


    public void makeAdditionalBankAccount() {
        customer.openAccount();
        System.out.println("Made a new account with ID " + customer.getAccounts().get(customer.getSize()-1).getAccountId());
    }

    public void switchBankAccounts() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("Which bank account would you like to switch to?");
        for (BankAccount a : customer.getAccounts()) {
            if (a.getStatus()) {
                System.out.print("Account: " + a.getAccountId() + "   ");
            }
        } 
        System.out.println();
        int selection = -1;
        
        while (selection < 0 || selection >= customer.getAccounts().size()) {
            selection = keyboardInput.nextInt();
            while (!customer.getAccounts().get(selection).getStatus()) {
                System.out.print("Enter account ID: ");
                selection = keyboardInput.nextInt();
            }
            
        } 
        currentAccount = customer.getAccounts().get(selection);
        System.out.println("Switched to account " + currentAccount.getAccountId());

    }

    // Transfer functionality
    public void performTransfer() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        System.out.println("Which bank account would you like to transfer to?");
        for (BankAccount a : customer.getAccounts()) {
            if (a.getStatus()) {
                System.out.print("Account: " + a.getAccountId() + "   ");
            }
        } 
        System.out.println();
        int selection = -1;
        
        while (selection < 0 || selection >= customer.getAccounts().size()) {
            selection = keyboardInput.nextInt();
            while (!customer.getAccounts().get(selection).getStatus()) {
                System.out.print("Enter account ID for account you want to transfer money to: ");
                selection = keyboardInput.nextInt();
            }
        } 
        BankAccount receiver = customer.getAccounts().get(selection);

        if (currentAccount == null) {
            System.out.println("Recipient account does not exist.");
            return;
        }

        System.out.print("Enter the amount to transfer: ");

        double amount = keyboardInput.nextDouble();

        try {

            // Call the transfer method in BankService
            customer.transfer(currentAccount, receiver, amount);

            System.out.println("Transfer successful!");

            System.out.println("Account " + currentAccount.getAccountId() + " new balance: $"
                    + currentAccount.getBalance());

            System.out.println("Account " + receiver.getAccountId() + " new balance: $"
                    + receiver.getBalance());

        } catch (IllegalArgumentException e) {

            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    // Close account functionality
    public void performCloseAccount() {
        System.out.println("You are currently in bank account " + currentAccount.getAccountId());
        if (customer.getSize() == 0) {
            System.out.println("No more accounts to close.");
            return;
        }

        System.out.print(
            "Are you sure you want to close account " + currentAccount.getAccountId() + "? (yes/no): "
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

        //sort transactions by date, regardless of account 
        allTransactions.sort((t1, t2) -> t2.getDate().compareTo(t1.getDate()));

        if (allTransactions.size() == 0) {
        System.out.println("No transaction history");
        }

        for (Transaction t : allTransactions) {
        String symbol = "";
        if (t.getType().equals("Deposit")) {
            symbol = "+$";
        } else if (t.getType().equals("Withdrawal")) {
            symbol = "-$";
        }
        System.out.println(t.getDate() + " | ID: " + t.getID() + " | " + t.getType() + " | " + symbol + t.getAmount());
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
         System.out.println("What type of transaction are you searching for?");
         System.out.println("'1' for Deposit, '2' for Withdrawal");
         int choice = keyboardInput.nextInt();
         List<Transaction> types;
         if (choice == 1) {
            types = currentAccount.getType("Deposit");
            System.out.println("Deposits");
         } else if (choice == 2) {
            types = currentAccount.getType("Withdrawal");
            System.out.println("Withdrawals:");
         } else {
            types = new ArrayList<>();
         }

         if (types.isEmpty()) {
            System.out.println("No transactions of this type");
         } else {
            for (Transaction t : types) {
                System.out.println(t.getDate() + " | ID: " + t.getID() + " | " + t.getAmount());
            }
        }
    }  

    public void createPassword() {
        if (customer.hasPassword()) {
            System.out.println("A password already exists");
            return;
        }

        while (true) {
            System.out.println("Create a password (at least " + Customer.MIN_PASSWORD_LENGTH + " characters long): ");

            if (!keyboardInput.hasNext()) {
                return;
            }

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
        int attempts = MAX_LOGIN_ATTEMPTS;
        
        while (attempts > 0) {
            if (!customer.hasPassword()) {
                System.out.println("Enter '#' to create a password: ");
            } else {
                System.out.println("Enter your password: ");
            }

            if (!keyboardInput.hasNext()) {
                return false;
            }

            String attempt = keyboardInput.next();

            if (customer.checkPassword(attempt)){
                System.out.println("Login successful.");
                return true;
            }

            if (!customer.hasPassword() && attempt.equals(CREATE_PASSWORD_COMMAND)) {
                createPassword();
                continue;
            }

            // Incorrect login attempt
            attempts--;

            System.out.println("Incorrect password. Attempts left: " + attempts);
        }

        System.out.println("Login failed. Please try again later.");

        return false;
    }


    public void run() {
        int selection = -1;
        while(selection != EXIT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        if (bankApp.login()) {
            bankApp.run();
        }
    }

}