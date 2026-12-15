package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Bank;
import main.Customer;
import main.InputReader;
import main.LoginMenu;
import main.PasswordManager;

public class LoginMenuTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private Bank bank;

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        // customer1 already exists; logins are kept in memory only
        bank = new Bank(new Customer("customer1", "password123"), new PasswordManager(null));
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    // Builds a login menu whose "keyboard" types the given input
    private LoginMenu loginWithInput(String input) {
        return new LoginMenu(bank, new InputReader(new Scanner(input)));
    }

    // ---------- Customer login ----------

    @Test
    public void testLoginWithCorrectDetails() {
        Customer loggedIn = loginWithInput("customer1\npassword123\n").customerLogin();

        assertSame(bank.findCustomer("customer1"), loggedIn);
        assertTrue(output.toString().contains("Welcome to 237 Bank, customer1!"));
    }

    @Test
    public void testLoginAfterOneWrongPassword() {
        Customer loggedIn = loginWithInput("customer1\nwrong\ncustomer1\npassword123\n").customerLogin();

        assertNotNull(loggedIn);
        assertTrue(output.toString().contains("Incorrect username or password."));
    }

    @Test
    public void testThreeWrongPasswordsFails() {
        Customer loggedIn = loginWithInput(
            "customer1\nwrong\ncustomer1\nwrong\ncustomer1\nwrong\n").customerLogin();

        assertNull(loggedIn);
        assertFalse(output.toString().contains("Login successful!"));
        assertTrue(output.toString().contains("Too many failed login attempts."));
    }

    @Test
    public void testUnknownUsernameFails() {
        Customer loggedIn = loginWithInput("nobody\npassword123\nnobody\nx\nnobody\nx\n").customerLogin();

        assertNull(loggedIn);
    }

    // ---------- Creating a customer account ----------

    @Test
    public void testCreateNewCustomer() {
        Customer created = loginWithInput("bob\nbobpass\n").createCustomerAccount();

        assertEquals("bob", created.getUsername());
        assertTrue(created.login("bob", "bobpass"));
        assertSame(created, bank.findCustomer("bob"));
    }

    @Test
    public void testNewCustomerStartsWithOneEmptyAccount() {
        Customer created = loginWithInput("bob\nbobpass\n").createCustomerAccount();

        assertEquals(1, created.getAccounts().size());
        assertEquals(0.0, created.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testDuplicateUsernameIsRejected() {
        // "customer1" is taken, so the user is asked again and picks "bob"
        Customer created = loginWithInput("customer1\nbob\nbobpass\n").createCustomerAccount();

        assertEquals("bob", created.getUsername());
        assertTrue(output.toString().contains("That username is already taken."));
        // The existing customer's password was not changed
        assertTrue(bank.findCustomer("customer1").login("customer1", "password123"));
    }

    @Test
    public void testShortPasswordIsRejected() {
        // "abc" is too short, so the user is asked again
        Customer created = loginWithInput("bob\nabc\nbobpass\n").createCustomerAccount();

        assertFalse(created.login("bob", "abc"));
        assertTrue(created.login("bob", "bobpass"));
    }

    @Test
    public void testNewCustomerCanLogIn() {
        LoginMenu login = loginWithInput("bob\nbobpass\nbob\nbobpass\n");
        Customer created = login.createCustomerAccount();

        assertSame(created, login.customerLogin());
    }
}
