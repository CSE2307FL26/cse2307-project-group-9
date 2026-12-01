
package test;

import org.junit.Test;
import static org.junit.jupiter.api.Assertions.*;

import main.Administrator;
import main.BankAccount;
import main.Transaction;


public class AdministratorTest {

    @Test
    public void testSuccessfulLogin() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        assertTrue(admin.login("admin1", "admin123"));
    }

    @Test
    public void testIncorrectUsername() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        assertFalse(admin.login("wrong", "admin123"));
    }

    @Test
    public void testIncorrectPassword() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        assertFalse(admin.login("admin1", "wrong"));
    }

    @Test
    public void testAddInterestPayment() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        BankAccount account = new BankAccount(1);
        account.deposit(1000);

        admin.addInterest(account, 50);

        assertEquals(1050, account.getBalance(), 0.001);
    }

    @Test
    public void testInterestPaymentIsRecorded() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        BankAccount account = new BankAccount(1);

        admin.addInterest(account, 25);

        assertEquals(1, account.getTransactionHistory().size());

        Transaction transaction =
            account.getTransactionHistory().get(0);

        assertEquals("Interest", transaction.getType());
        assertEquals(25, transaction.getAmount(), 0.001);
    }

    @Test
    public void testInvalidInterestPayment() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        BankAccount account = new BankAccount(1);

        assertThrows(IllegalArgumentException.class, () -> {
            admin.addInterest(account, -50);
        });

        assertEquals(0, account.getBalance(), 0.001);
    }
}