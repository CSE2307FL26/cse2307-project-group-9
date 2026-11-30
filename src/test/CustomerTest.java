package test;

import org.junit.Test;

import main.BankAccount;
import main.Customer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class CustomerTest {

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
}
