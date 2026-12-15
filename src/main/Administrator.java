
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

    // Add interest
    public void addInterest(BankAccount account, double amount) {

        validateAccount(account);
        account.addInterestPayment(amount);
    }

    // Collect fees
    public void collectFee(BankAccount account, double amount) {

        validateAccount(account);
        account.deductFee(amount);
    }

    // Freeze account
    public void freezeAccount(BankAccount account) {

        validateAccount(account);
        account.setFrozen(true);
    }

    // Unfreeze account
    public void unfreezeAccount(BankAccount account) {

        validateAccount(account);
        account.setFrozen(false);
    }

    // Shared account validation
    private void validateAccount(BankAccount account) {

        if (account == null) {
            throw new IllegalArgumentException(
                "Bank account cannot be null."
            );
        }
    }
}
