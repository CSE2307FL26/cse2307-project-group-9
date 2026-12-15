package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import main.Administrator;
import main.BankAccount;
import main.Customer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CustomerTest {

    @Test
    public void customerShouldBeAbleToLoginWithCorrectCredentials() {

        Customer customer = new Customer("john123", "password123");

        assertTrue(customer.login("john123", "password123"));
    }

    @Test
    public void customerShouldNotLoginWithIncorrectPassword() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login("john123", "wrongpassword"));
    }

    @Test
    public void customerShouldNotLoginWithIncorrectUsername() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login("wronguser", "password123"));
    }

    @Test
    public void customerShouldNotLoginWithEmptyCredentials() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login("", ""));
    }

    @Test
    public void customerShouldNotLoginWithNullCredentials() {

        Customer customer = new Customer("john123", "password123");

        assertFalse(customer.login(null, null));
    }

    @Test
    public void customerShouldNotAllowEmptyStoredCredentials() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Customer("", "");
        });
    }

    @Test
    public void testNewCustomer() {
        Customer customer = new Customer();

        // A new customer starts with one account, ID 0
        assertEquals(1, customer.getAccounts().size());

        BankAccount first = customer.getAccounts().get(0);
        assertEquals(0, first.getAccountId());
        assertEquals(0.0, first.getBalance(), 0.001);
        assertTrue(first.getStatus());
    }

    @Test
    public void testGetSize() {
        Customer customer = new Customer();
        assertEquals(1, customer.getSize());

        customer.openAccount();
        customer.openAccount();
        assertEquals(3, customer.getSize());
    }

    @Test
    public void testOpenAccount() {
        Customer customer = new Customer();

        BankAccount second = customer.openAccount();
        BankAccount third = customer.openAccount();

        assertEquals(1, second.getAccountId());
        assertEquals(2, third.getAccountId());
        assertSame(second, customer.getAccounts().get(1));
        assertSame(third, customer.getAccounts().get(2));

        assertEquals(0.0, second.getBalance(), 0.001);
        assertTrue(second.getStatus());
    }

    @Test
    public void testCloseAccount() {
        Customer customer = new Customer();
        BankAccount second = customer.openAccount();
        second.deposit(100);

        assertTrue(customer.closeAccount(1));

        assertFalse(second.getStatus());
        assertEquals(0.0, second.getBalance(), 0.001);

        assertEquals(1, customer.getSize());
        assertEquals(2, customer.getAccounts().size());
    }

    @Test
    public void testCloseExistingAccount() {

        Customer bankService = new Customer(); //opens accountNumber 0

        bankService.openAccount(); //opens accountNumber 1

        boolean result = bankService.closeAccount(1);

        assertTrue("The account has closed successfully", result);
        // Closed accounts stay in the list but are marked inactive
        assertFalse("The account should no longer be active",
                bankService.getAccounts().get(1).getStatus());
    }

    @Test
    public void testCloseAccountDoesNotAffectOtherAccounts() {
        Customer customer = new Customer();
        BankAccount first = customer.getAccounts().get(0);
        first.deposit(50);
        customer.openAccount();

        customer.closeAccount(1);

        assertTrue(first.getStatus());
        assertEquals(50.0, first.getBalance(), 0.001);
    }

    @Test
    public void testOpenAccountAfterCloseGetsNewId() {
        Customer customer = new Customer();
        customer.openAccount();     // ID 1
        customer.closeAccount(1);

        // The next account should not reuse ID 1
        BankAccount next = customer.openAccount();
        assertEquals(2, next.getAccountId());
        assertEquals(2, customer.getSize());
    }

    @Test
    public void testGetOpenAccountsExcept() {
        Customer customer = new Customer();
        BankAccount first = customer.getAccounts().get(0);
        BankAccount second = customer.openAccount();
        BankAccount third = customer.openAccount();
        customer.closeAccount(2);

        // Leaves out closed accounts and the one passed in
        assertEquals(1, customer.getOpenAccountsExcept(first).size());
        assertSame(second, customer.getOpenAccountsExcept(first).get(0));
        assertFalse(customer.getOpenAccountsExcept(null).contains(third));
        assertEquals(2, customer.getOpenAccountsExcept(null).size());
    }

    // ---------- Transfer tests ----------

    @Test
    public void testTransferMoneyBetweenAccounts() {

        Customer bank = new Customer();
        BankAccount account1 = bank.getAccounts().get(0); //ID: 0
        BankAccount account2 = bank.openAccount();        //ID: 1
        account1.deposit(10);
        account2.deposit(10);

        bank.transfer(account1, account2, 5);

        assertEquals(5.00, account1.getBalance(), 0.001);
        assertEquals(15.00, account2.getBalance(), 0.001);
    }

    @Test
    public void testTransferWithInsufficientFunds() {

        Customer bank = new Customer();
        BankAccount account1 = bank.getAccounts().get(0);
        BankAccount account2 = bank.openAccount();
        account1.deposit(100.00);
        account2.deposit(500.00);

        assertThrows(IllegalArgumentException.class, () -> {
            bank.transfer(account1, account2, 200.00);
        });

        assertEquals(100.00, account1.getBalance(), 0.001);
        assertEquals(500.00, account2.getBalance(), 0.001);
    }

    @Test
    public void testNegativeTransfer() {

        Customer bank = new Customer();
        BankAccount account1 = bank.getAccounts().get(0);
        BankAccount account2 = bank.openAccount();
        account1.deposit(1000.00);
        account2.deposit(500.00);

        assertThrows(IllegalArgumentException.class, () -> {
            bank.transfer(account1, account2, -100.00);
        });

        assertEquals(1000.00, account1.getBalance(), 0.001);
        assertEquals(500.00, account2.getBalance(), 0.001);
    }

    @Test
    public void testZeroDollarTransfer() {

        Customer bank = new Customer();
        BankAccount account1 = bank.getAccounts().get(0);
        BankAccount account2 = bank.openAccount();
        account1.deposit(1000.00);
        account2.deposit(500.00);

        assertThrows(IllegalArgumentException.class, () -> {
            bank.transfer(account1, account2, 0.00);
        });

        assertEquals(1000.00, account1.getBalance(), 0.001);
        assertEquals(500.00, account2.getBalance(), 0.001);
    }

    @Test
    public void testTransferToSameAccount() {

        Customer bank = new Customer();
        BankAccount account1 = bank.getAccounts().get(0);
        account1.deposit(1000.00);

        assertThrows(IllegalArgumentException.class, () -> {
            bank.transfer(account1, account1, 200.00);
        });

        assertEquals(1000.00, account1.getBalance(), 0.001);
    }

    // ---------- Frozen accounts ----------

    @Test
    public void testCannotCloseFrozenAccount() {
        Customer customer = new Customer();
        BankAccount second = customer.openAccount();
        second.deposit(100);
        new Administrator("admin1", "admin123").freezeAccount(second);

        assertFalse(customer.closeAccount(1));
        assertTrue(second.getStatus());
        assertEquals(100, second.getBalance(), 0.001);
        assertEquals(2, customer.getSize());
    }

    @Test
    public void testCloseAccountAfterUnfreezing() {
        Administrator admin = new Administrator("admin1", "admin123");
        Customer customer = new Customer();
        BankAccount second = customer.openAccount();

        admin.freezeAccount(second);
        admin.unfreezeAccount(second);

        assertTrue(customer.closeAccount(1));
        assertFalse(second.getStatus());
    }

    @Test
    public void testTransferFromFrozenAccount() {
        Customer customer = new Customer();
        BankAccount sender = customer.getAccounts().get(0);
        BankAccount receiver = customer.openAccount();
        sender.deposit(100);
        new Administrator("admin1", "admin123").freezeAccount(sender);

        assertThrows(IllegalArgumentException.class, () -> customer.transfer(sender, receiver, 50));
        assertEquals(100, sender.getBalance(), 0.001);
        assertEquals(0, receiver.getBalance(), 0.001);
    }

    @Test
    public void testTransferIntoFrozenAccount() {
        Customer customer = new Customer();
        BankAccount sender = customer.getAccounts().get(0);
        BankAccount receiver = customer.openAccount();
        sender.deposit(100);
        new Administrator("admin1", "admin123").freezeAccount(receiver);

        customer.transfer(sender, receiver, 50);   // money can still go in

        assertEquals(50, sender.getBalance(), 0.001);
        assertEquals(50, receiver.getBalance(), 0.001);
    }
}
