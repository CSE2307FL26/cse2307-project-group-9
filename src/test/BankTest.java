package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Bank;
import main.Customer;
import main.PasswordManager;

public class BankTest {

    private PasswordManager passwordManager;
    private Customer first;
    private Bank bank;

    @BeforeEach
    public void setUp() {
        passwordManager = new PasswordManager(null);   // in memory only
        first = new Customer("customer1", "password123");
        bank = new Bank(first, passwordManager);
    }

    @Test
    public void testStartsWithFirstCustomer() {
        assertEquals(1, bank.getCustomers().size());
        assertSame(first, bank.findCustomer("customer1"));
    }

    @Test
    public void testUnknownCustomerNotFound() {
        assertNull(bank.findCustomer("nobody"));
    }

    @Test
    public void testAddCustomer() {
        Customer bob = bank.addCustomer("bob", "bobpass");

        assertSame(bob, bank.findCustomer("bob"));
        assertTrue(bob.login("bob", "bobpass"));
        assertEquals(2, bank.getCustomers().size());
    }

    @Test
    public void testAddCustomerSavesLogin() {
        bank.addCustomer("bob", "bobpass");

        assertTrue(passwordManager.checkLogin("bob", "bobpass"));
    }

    @Test
    public void testCustomersHaveSeparateAccounts() {
        Customer bob = bank.addCustomer("bob", "bobpass");
        bob.getAccounts().get(0).deposit(50);

        assertEquals(50.0, bob.getAccounts().get(0).getBalance(), 0.001);
        assertEquals(0.0, first.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testLoadsSavedLogins() {
        passwordManager.addPassword("alice", "alicepw");

        Bank reopened = new Bank(new Customer("customer1", "password123"), passwordManager);

        Customer alice = reopened.findCustomer("alice");
        assertNotNull(alice);
        assertTrue(alice.login("alice", "alicepw"));
    }

    @Test
    public void testSavedLoginDoesNotReplaceFirstCustomer() {
        passwordManager.addPassword("customer1", "otherpw");

        Bank reopened = new Bank(first, passwordManager);

        assertEquals(1, reopened.getCustomers().size());
        assertSame(first, reopened.findCustomer("customer1"));
    }
}
