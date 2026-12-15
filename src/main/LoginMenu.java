package main;

// Handles customer login and creating new customer accounts.
public class LoginMenu {

    private static final int MAX_ATTEMPTS = 3;
    private static final int MIN_PASSWORD_LENGTH = 4;

    private Bank bank;
    private InputReader input;

    public LoginMenu(Bank bank, InputReader input) {
        this.bank = bank;
        this.input = input;
    }

    // Gives the customer 3 tries to log in.
    // Returns the customer who logged in, or null if every try failed.
    public Customer customerLogin() {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            System.out.print("Enter username: ");
            String username = input.readWord();
            System.out.print("Enter password: ");
            String password = input.readWord();

            Customer found = bank.findCustomer(username);
            if (found != null && found.login(username, password)) {
                System.out.println("Login successful!");
                System.out.println("Welcome to 237 Bank, " + username + "!");
                return found;
            }
            System.out.println("Incorrect username or password.");
        }
        System.out.println("Too many failed login attempts.");
        return null;
    }

    // Creates a new customer with their own username and password
    public Customer createCustomerAccount() {
        String username = askForNewUsername();
        String password = askForNewPassword();

        Customer newCustomer = bank.addCustomer(username, password);
        System.out.println("Account created! Please log in as " + username + ".");
        return newCustomer;
    }

    // Asks until the user picks a username nobody else has
    private String askForNewUsername() {
        while (true) {
            System.out.print("Choose a username: ");
            String username = input.readWord();
            if (bank.findCustomer(username) == null) {
                return username;
            }
            System.out.println("That username is already taken.");
        }
    }

    // Asks until the password is long enough
    private String askForNewPassword() {
        String password = "";
        while (password.length() < MIN_PASSWORD_LENGTH) {
            System.out.print("Create a password (at least " + MIN_PASSWORD_LENGTH + " characters): ");
            password = input.readWord();
        }
        return password;
    }
}
