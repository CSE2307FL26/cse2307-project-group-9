package main;

import java.util.List;
import java.util.Scanner;


public class MainMenu {

    private static final int EXIT_SELECTION = 2;
	private static final int MAX_SELECTION = 7;

	private BankAccount currentAccount;
    private Customer customer;
    private Scanner keyboardInput;

    public MainMenu() {
        this.customer = new Customer();
        this.keyboardInput = new Scanner(System.in);
        this.currentAccount = customer.getAccounts().get(0);

    }
    public void createPassword() {
        String pw = "";
        while (pw.length() < 4) {
            System.out.print("Create a password (at least 4 characters): ");
            pw = keyboardInput.next();
        }
        customer.setPassword(pw);
        System.out.println("Password set.");
    }
    
    public boolean login() {
        int attempts = 3;
        while (attempts > 0) {
            System.out.print("Enter your password: ");
            String attempt = keyboardInput.next();
           if (customer.checkPassword(attempt)) {
                System.out.println("Login successful.");
                return true;
            }
            attempts--;
            System.out.println("Incorrect password. Attempts left: " + attempts);
        }
        return false;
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
        bankApp.createPassword();  
        if (bankApp.login()) {
            bankApp.run();
}
        bankApp.run();
    }

}



