package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

import main.Customer;
import main.MainMenu;

public class CreateAccountTest {

    // Builds a menu whose "keyboard" types the given input
    private MainMenu menuWithInput(String input) {
        Customer existing = new Customer("customer1", "password123");
        return new MainMenu(existing, new Scanner(input));
    }

    @Test
    public void testCreateNewCustomer() {
        MainMenu menu = menuWithInput("bob\nbobpass\n");

        Customer created = menu.createCustomerAccount();

        assertEquals("bob", created.getUsername());
        assertTrue(created.login("bob", "bobpass"));
        assertSame(created, menu.findCustomer("bob"));
    }

    @Test
    public void testNewCustomerStartsWithOneEmptyAccount() {
        MainMenu menu = menuWithInput("bob\nbobpass\n");

        Customer created = menu.createCustomerAccount();

        assertEquals(1, created.getAccounts().size());
        assertEquals(0.0, created.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testDuplicateUsernameIsRejected() {
        // "customer1" is taken, so the user is asked again and picks "bob"
        MainMenu menu = menuWithInput("customer1\nbob\nbobpass\n");

        Customer created = menu.createCustomerAccount();

        assertEquals("bob", created.getUsername());
        // The existing customer's password was not changed
        assertTrue(menu.findCustomer("customer1").login("customer1", "password123"));
    }

    @Test
    public void testShortPasswordIsRejected() {
        // "abc" is too short, so the user is asked again
        MainMenu menu = menuWithInput("bob\nabc\nbobpass\n");

        Customer created = menu.createCustomerAccount();

        assertFalse(created.login("bob", "abc"));
        assertTrue(created.login("bob", "bobpass"));
    }

    @Test
    public void testNewCustomerCanLogIn() {
        MainMenu menu = menuWithInput("bob\nbobpass\nbob\nbobpass\n");

        menu.createCustomerAccount();

        assertTrue(menu.customerLogin());
    }

    @Test
    public void testCustomersHaveSeparateAccounts() {
        MainMenu menu = menuWithInput("bob\nbobpass\n");

        Customer bob = menu.createCustomerAccount();
        Customer existing = menu.findCustomer("customer1");

        bob.getAccounts().get(0).deposit(50);

        assertEquals(50.0, bob.getAccounts().get(0).getBalance(), 0.001);
        assertEquals(0.0, existing.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testUnknownCustomerNotFound() {
        MainMenu menu = menuWithInput("");

        assertNull(menu.findCustomer("nobody"));
    }
}
