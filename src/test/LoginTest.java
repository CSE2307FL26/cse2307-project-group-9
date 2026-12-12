
package test;

import main.Customer;
import main.MainMenu;

import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {

    private Customer customer;

    @BeforeEach
    public void setUp() {
        customer = new Customer();
    }

    @Test
    public void testCreatePassword() {
        customer.setPassword("Bank123");

        assertTrue(customer.hasPassword());
        assertTrue(customer.checkPassword("Bank123"));
    }

    @Test
    public void testMinimumLengthPassword() {
        customer.setPassword("1234");

        assertTrue(customer.checkPassword("1234"));
    }

    @Test
    public void testPasswordTooShort() {
        assertThrows(IllegalArgumentException.class, () -> {
            customer.setPassword("123");
        });
    }

    @Test
    public void testEmptyPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            customer.setPassword("");
        });
    }

    @Test
    public void testNullPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            customer.setPassword(null);
        });
    }

    @Test
    public void testCorrectPassword() {
        customer.setPassword("Bank123");

        assertTrue(customer.checkPassword("Bank123"));
    }

    @Test
    public void testIncorrectPassword() {
        customer.setPassword("Bank123");

        assertFalse(customer.checkPassword("Wrong123"));
    }

    @Test
    public void testLoginWithoutPassword() {
        assertFalse(customer.hasPassword());
        assertFalse(customer.checkPassword("Bank123"));
    }

    @Test
    public void testCaseSensitivePassword() {
        customer.setPassword("Bank123");

        assertFalse(customer.checkPassword("bank123"));
    }

    @Test
    public void testCannotOverwritePassword() {
        customer.setPassword("Bank123");

        assertThrows(IllegalStateException.class, () -> {
            customer.setPassword("NewPassword");
        });

        assertTrue(customer.checkPassword("Bank123"));
    }

    @Test
    public void testLoginAfterIncorrectAttempt() {
        customer.setPassword("Bank123");

        Scanner input = new Scanner("Wrong123 Bank123");
        MainMenu menu = new MainMenu(customer, input);

        assertTrue(menu.login());
    }

    @Test
    public void testThreeFailedLoginAttempts() {
        customer.setPassword("Bank123");

        Scanner input = new Scanner("wrong1 wrong2 wrong3");
        MainMenu menu = new MainMenu(customer, input);

        assertFalse(menu.login());
    }

    @Test
    public void testCreatePasswordAndLogin() {
        Scanner input = new Scanner("# Bank123 Bank123");
        MainMenu menu = new MainMenu(customer, input);

        assertTrue(menu.login());
        assertTrue(customer.checkPassword("Bank123"));
    }

    @Test
    public void testUnauthorizedPasswordReset() {
        customer.setPassword("Bank123");

        Scanner input = new Scanner("# NewPassword NewPassword");
        MainMenu menu = new MainMenu(customer, input);

        assertFalse(menu.login());
        assertTrue(customer.checkPassword("Bank123"));
        assertFalse(customer.checkPassword("NewPassword"));
    }

    @Test
    public void testExitAfterLogin() {
        customer.setPassword("Bank123");

        Scanner input = new Scanner("Bank123 2");
        MainMenu menu = new MainMenu(customer, input);

        assertTrue(menu.login());
        assertDoesNotThrow(() -> menu.run());
        assertFalse(input.hasNext());
    }

    @Test
    public void testDepositAfterLogin() {
        customer.setPassword("Bank123");

        Scanner input = new Scanner("Bank123 1 100 2");
        MainMenu menu = new MainMenu(customer, input);

        assertTrue(menu.login());
        menu.run();

        assertEquals(100.0,
            customer.getAccounts().get(0).getBalance(),
            0.001);
}
}
