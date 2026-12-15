package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Administrator;
import main.AdministratorMenu;
import main.Bank;
import main.BankAccount;
import main.Customer;
import main.InputReader;
import main.PasswordManager;

public class AdministratorMenuTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private Customer customer;
    private BankAccount account;
    private Bank bank;

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        customer = new Customer("customer1", "password123");
        account = customer.getAccounts().get(0);
        account.deposit(100);
        bank = new Bank(customer, new PasswordManager(null));
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    // Builds an administrator menu whose "keyboard" types the given input
    private AdministratorMenu menuWithInput(String input) {
        return new AdministratorMenu(new Administrator("admin1", "admin123"),
            bank, new InputReader(new Scanner(input)));
    }

    // ---------- Login ----------

    @Test
    public void testLoginWithCorrectDetails() {
        assertTrue(menuWithInput("admin1\nadmin123\n").login());
    }

    @Test
    public void testThreeWrongPasswordsFails() {
        assertFalse(menuWithInput("admin1\nx\nadmin1\ny\nadmin1\nz\n").login());
        assertTrue(output.toString().contains("Too many failed login attempts."));
    }

    // ---------- Interest payments ----------

    @Test
    public void testAddInterest() {
        menuWithInput("customer1\n0\n5\n").performAddInterest();

        assertEquals(105.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("New account balance: $105.00"));
    }

    @Test
    public void testNegativeInterestFails() {
        menuWithInput("customer1\n0\n-5\n").performAddInterest();

        assertEquals(100.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("Interest payment failed"));
    }

    @Test
    public void testInterestForUnknownCustomer() {
        menuWithInput("nobody\n").performAddInterest();

        assertTrue(output.toString().contains("Customer not found."));
    }

    @Test
    public void testInterestCannotBeAddedToClosedAccount() {
        BankAccount second = customer.openAccount();
        customer.closeAccount(1);

        menuWithInput("customer1\n1\n").performAddInterest();

        assertEquals(0.0, second.getBalance(), 0.001);
        assertTrue(output.toString().contains("Account not found or closed."));
    }

    // ---------- Fees ----------

    @Test
    public void testCollectFee() {
        menuWithInput("customer1\n0\n30\n").performCollectFee();

        assertEquals(70.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("Fee collection successful!"));
    }

    @Test
    public void testFeeLargerThanBalanceFails() {
        menuWithInput("customer1\n0\n500\n").performCollectFee();

        assertEquals(100.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("Fee collection failed"));
    }

    // ---------- Menu ----------

    @Test
    public void testRunUntilLogOut() {
        menuWithInput("1\ncustomer1\n0\n5\n2\n").run();

        assertEquals(105.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("Logged out of the administrator menu."));
    }
}
