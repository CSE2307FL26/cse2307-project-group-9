package main;

// The administrator's side of the app: logging in, adding interest
// payments, collecting fees, and freezing or unfreezing customers' accounts.
public class AdministratorMenu {

    private static final int MAX_ATTEMPTS = 3;
    private static final int LOGOUT_SELECTION = 2;
    private static final int MAX_SELECTION = 5;

    private Administrator administrator;
    private Bank bank;
    private InputReader input;

    public AdministratorMenu(Administrator administrator, Bank bank, InputReader input) {
        this.administrator = administrator;
        this.bank = bank;
        this.input = input;
    }

    // Gives the administrator 3 tries to log in
    public boolean login() {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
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
        }
        System.out.println("Too many failed login attempts.");
        return false;
    }

    // Shows the administrator menu until the administrator logs out
    public void run() {
        int selection = -1;
        while (selection != LOGOUT_SELECTION) {
            displayOptions();
            selection = input.readChoice("Please make a selection: ", MAX_SELECTION);

            switch (selection) {
                case 1: performAddInterest(); break;
                case 3: performCollectFee(); break;
                case 4: performFreezeAccount(); break;
                case 5: performUnfreezeAccount(); break;
            }
        }
        System.out.println("Logged out of the administrator menu.");
    }

    public void displayOptions() {
        System.out.println("\n237 Bank Administrator Menu");
        System.out.println("1. Add interest payment");
        System.out.println("2. Log out");
        System.out.println("3. Collect account fee");
        System.out.println("4. Freeze bank account");
        System.out.println("5. Unfreeze bank account");
    }

    public void performAddInterest() {
        BankAccount account = chooseCustomerAccount();
        if (account == null) {
            return;
        }

        System.out.print("Enter interest payment amount: $");
        double amount = input.readDouble();

        try {
            administrator.addInterest(account, amount);
            System.out.println("Interest payment successful!");
            printNewBalance(account);
        } catch (IllegalArgumentException e) {
            System.out.println("Interest payment failed: " + e.getMessage());
        }
    }

    public void performCollectFee() {
        BankAccount account = chooseCustomerAccount();
        if (account == null) {
            return;
        }

        System.out.print("Enter fee amount: $");
        double amount = input.readDouble();

        try {
            administrator.collectFee(account, amount);
            System.out.println("Fee collection successful!");
            printNewBalance(account);
        } catch (IllegalArgumentException e) {
            System.out.println("Fee collection failed: " + e.getMessage());
        }
    }

    // A frozen account stays open, but the customer cannot withdraw,
    // transfer money out of it, or close it
    public void performFreezeAccount() {
        BankAccount account = chooseCustomerAccount();
        if (account == null) {
            return;
        }
        if (account.isFrozen()) {
            System.out.println("Account is already frozen.");
            return;
        }
        administrator.freezeAccount(account);
        System.out.println("Account " + account.getAccountId() + " successfully frozen!");
    }

    public void performUnfreezeAccount() {
        BankAccount account = chooseCustomerAccount();
        if (account == null) {
            return;
        }
        if (!account.isFrozen()) {
            System.out.println("Account is not frozen.");
            return;
        }
        administrator.unfreezeAccount(account);
        System.out.println("Account " + account.getAccountId() + " successfully unfrozen!");
    }

    // Asks for a customer and one of their open accounts.
    // Returns null (after saying why) if either cannot be found.
    private BankAccount chooseCustomerAccount() {
        System.out.print("\nEnter the customer's username: ");
        Customer owner = bank.findCustomer(input.readWord());

        if (owner == null) {
            System.out.println("Customer not found.");
            return null;
        }

        printOpenAccounts(owner);
        System.out.print("\nEnter account ID: ");
        BankAccount account = findOpenAccount(owner, input.readInt());

        if (account == null) {
            System.out.println("Account not found or closed.");
        }
        return account;
    }

    private void printOpenAccounts(Customer owner) {
        System.out.println("\nOpen bank accounts:");
        for (BankAccount account : owner.getOpenAccountsExcept(null)) {
            System.out.println("Account ID: " + account.getAccountId() +
                " | Balance: $" + String.format("%.2f", account.getBalance()) +
                (account.isFrozen() ? " | Frozen" : ""));
        }
    }

    // Returns the open account with this ID, or null (closed accounts cannot be chosen)
    private BankAccount findOpenAccount(Customer owner, int accountId) {
        for (BankAccount account : owner.getOpenAccountsExcept(null)) {
            if (account.getAccountId() == accountId) {
                return account;
            }
        }
        return null;
    }

    private void printNewBalance(BankAccount account) {
        System.out.println("New account balance: $" + String.format("%.2f", account.getBalance()));
    }
}
