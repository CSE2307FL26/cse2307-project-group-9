package main;

// Lets a logged-in customer change their password and username.
// MainMenu creates one of these each time a customer logs in.
public class SettingsMenu {

    private static final int MIN_PASSWORD_LENGTH = 4;

    private Customer customer;
    private PasswordManager passwordManager;
    private InputReader input;

    public SettingsMenu(Customer customer, PasswordManager passwordManager, InputReader input) {
        this.customer = customer;
        this.passwordManager = passwordManager;
        this.input = input;
    }

    // Asks for the current password first, then saves the new one
    public boolean changePassword() {
        System.out.print("Enter current password: ");
        if (!customer.checkPassword(input.readWord())) {
            System.out.println("Incorrect password. No changes made.");
            return false;
        }
        String newPassword = "";
        while (newPassword.length() < MIN_PASSWORD_LENGTH) {
            System.out.print("New password (at least " + MIN_PASSWORD_LENGTH + " characters): ");
            newPassword = input.readWord();
        }
        customer.setPassword(newPassword);
        passwordManager.changePassword(customer.getUsername(), newPassword);
        System.out.println("Password changed.");
        return true;
    }

    // Saves a new username if nobody else has it
    public boolean changeUsername() {
        System.out.print("Enter new username: ");
        String newUsername = input.readWord();
        if (!passwordManager.changeId(customer.getUsername(), newUsername)) {
            System.out.println("That username is taken. No changes made.");
            return false;
        }
        customer.setUsername(newUsername);
        System.out.println("Username changed to " + newUsername + ".");
        return true;
    }
}
