
package main;

public class Administrator {

    private String username;
    private String password;

    // Constructor
    public Administrator(String username, String password) {

        if (username == null || username.isBlank() ||
            password == null || password.isBlank()) {

            throw new IllegalArgumentException(
                "Username and password cannot be empty."
            );
        }

        this.username = username;
        this.password = password;
    }

    // Administrator login
    public boolean login(String username, String password) {

        if (username == null || password == null) {
            return false;
        }

        return this.username.equals(username) &&
               this.password.equals(password);
    }

    // Add interest to an existing bank account
    public void addInterest(BankAccount account, double amount) {

        validateAccount(account);
        account.addInterestPayment(amount);
    }

    // Collect a fee from an existing bank account
    public void collectFee(BankAccount account, double amount) {

        validateAccount(account);
        account.deductFee(amount);
    }

    // Stops money being taken out of the account until it is unfrozen
    public void freezeAccount(BankAccount account) {
        validateAccount(account);
        account.setFrozen(true);
    }

    public void unfreezeAccount(BankAccount account) {
        validateAccount(account);
        account.setFrozen(false);
    }

    private void validateAccount(BankAccount account) {

        if (account == null) {
            throw new IllegalArgumentException(
                "Bank account cannot be null."
            );
        }
    }
}
