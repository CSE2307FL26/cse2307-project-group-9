package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Customer;
import main.MainMenu;

// Runs the whole app through MainMenu with typed input and checks what it prints
public class MainMenuTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private Customer customer;
    private MainMenu menu;

    @BeforeEach
    public void setUp() {
        // Capture what the app prints so the tests can check it
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        customer = new Customer("customer1", "password123");
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    // Runs the app with the given typed input. Every input must end by
    // choosing "4. Exit the app" so the app finishes.
    private String runWithInput(String input) {
        menu = new MainMenu(customer, new Scanner(input));
        menu.run();
        return output.toString();
    }

    private int count(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    @Test
    public void testCustomerLogOutReturnsToStartMenu() {
        String result = runWithInput(
            "1\ncustomer1\npassword123\n" +  // log in
            "2\n" +                          // log out
            "4\n");                          // exit

        assertTrue(result.contains("You have been logged out."));
        // The start menu is shown again after logging out
        assertEquals(2, count(result, "1. Customer Login"));
        assertTrue(result.contains("Thank you for using 237 Bank!"));
    }

    @Test
    public void testCustomerCanLogBackInAfterLogOut() {
        String result = runWithInput(
            "1\ncustomer1\npassword123\n2\n" +  // log in, log out
            "1\ncustomer1\npassword123\n2\n" +  // log in again, log out
            "4\n");

        assertEquals(2, count(result, "Login successful!"));
        assertEquals(2, count(result, "You have been logged out."));
    }

    @Test
    public void testMoneyIsKeptAfterLogOut() {
        runWithInput(
            "1\ncustomer1\npassword123\n" +
            "1\n40\n" +   // deposit $40
            "2\n" +       // log out
            "1\ncustomer1\npassword123\n" +
            "2\n4\n");

        assertEquals(40.0, customer.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testLogInAgainStartsInFirstOpenAccount() {
        String result = runWithInput(
            "1\ncustomer1\npassword123\n" +
            "6\n" +       // open account 1
            "7\n1\n" +    // switch to account 1
            "2\n" +       // log out
            "1\ncustomer1\npassword123\n" +
            "2\n4\n");

        // After logging back in, the menu is for account 0 again
        String afterSecondLogin = result.substring(result.lastIndexOf("Login successful!"));
        assertTrue(afterSecondLogin.contains("237 Bank Menu (account 0)"));
    }

    @Test
    public void testNewCustomerCanLogOutAndLogBackIn() {
        String result = runWithInput(
            "3\nbob\nbobpass\n" +     // create bob
            "bob\nbobpass\n" +        // log in as bob
            "1\n25\n" +               // deposit $25
            "2\n" +                   // log out
            "1\nbob\nbobpass\n" +     // log back in as bob
            "2\n4\n");

        assertEquals(2, count(result, "Welcome to 237 Bank, bob!"));
        Customer bob = menu.findCustomer("bob");
        assertEquals(25.0, bob.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testDifferentCustomerAfterLogOut() {
        String result = runWithInput(
            "3\nbob\nbobpass\nbob\nbobpass\n" +  // create and log in as bob
            "1\n25\n" +                          // bob deposits $25
            "2\n" +                              // bob logs out
            "1\ncustomer1\npassword123\n" +      // customer1 logs in
            "5\n" +                              // check balance
            "2\n4\n");

        // customer1 sees their own balance, not bob's
        String afterSwitch = result.substring(result.indexOf("Welcome to 237 Bank, customer1!"));
        assertTrue(afterSwitch.contains("Your current balance is $0.00"));
    }

    @Test
    public void testAdministratorLogOutReturnsToStartMenu() {
        String result = runWithInput(
            "2\nadmin1\nadmin123\n" +  // admin log in
            "2\n" +                    // log out
            "4\n");

        assertTrue(result.contains("Logged out of the administrator menu."));
        assertEquals(2, count(result, "1. Customer Login"));
    }

    @Test
    public void testSwitchFromAdministratorToCustomer() {
        String result = runWithInput(
            "2\nadmin1\nadmin123\n2\n" +       // admin logs in and out
            "1\ncustomer1\npassword123\n2\n" + // customer logs in and out
            "4\n");

        assertTrue(result.contains("Administrator login successful!"));
        assertTrue(result.contains("Login successful!"));
    }

    @Test
    public void testFailedLoginReturnsToStartMenu() {
        String result = runWithInput(
            "1\nx\ny\nx\ny\nx\ny\n" +  // three failed logins
            "4\n");

        assertTrue(result.contains("Too many failed login attempts."));
        assertEquals(2, count(result, "1. Customer Login"));
        assertFalse(result.contains("237 Bank Menu"));   // never reached the customer menu
    }

    @Test
    public void testWrongPasswordDoesNotOpenMenu() {
        String result = runWithInput(
            "1\ncustomer1\nwrong\ncustomer1\nwrong\ncustomer1\nwrong\n" +
            "4\n");

        assertEquals(3, count(result, "Incorrect username or password."));
        assertFalse(result.contains("Login successful!"));
        assertFalse(result.contains("237 Bank Menu"));
    }

    @Test
    public void testLoginWorksAfterWrongPassword() {
        String result = runWithInput(
            "1\ncustomer1\nwrong\ncustomer1\npassword123\n" +  // wrong, then right
            "2\n4\n");

        assertEquals(1, count(result, "Incorrect username or password."));
        assertTrue(result.contains("237 Bank Menu (account 0)"));
    }

    @Test
    public void testFailedAdministratorLoginDoesNotOpenMenu() {
        String result = runWithInput(
            "2\nadmin1\nx\nadmin1\nx\nadmin1\nx\n" +
            "4\n");

        assertTrue(result.contains("Too many failed login attempts."));
        assertFalse(result.contains("Administrator Menu"));
    }

    @Test
    public void testAdministratorAddsInterestFromMenu() {
        customer.getAccounts().get(0).deposit(100);
        String result = runWithInput(
            "2\nadmin1\nadmin123\n" +
            "1\ncustomer1\n0\n5\n" +   // add $5 interest to customer1's account 0
            "2\n4\n");

        assertTrue(result.contains("Interest payment successful!"));
        assertEquals(105.0, customer.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testSetLowBalanceWarningFromMenu() {
        customer.getAccounts().get(0).deposit(100);
        String result = runWithInput(
            "1\ncustomer1\npassword123\n" +  // log in
            "12\n40\n" +                     // set warning to $40
            "4\n70\nno\n" +                  // try to withdraw $70, say no
            "2\n4\n");                       // log out, exit

        assertTrue(result.contains("12. Set low-balance warning"));
        assertTrue(result.contains("Low-balance warning set to $40.00"));
        assertTrue(result.contains("Withdrawal cancelled."));
        assertEquals(100.0, customer.getAccounts().get(0).getBalance(), 0.001);
    }

    @Test
    public void testExitWithoutLoggingIn() {
        String result = runWithInput("4\n");

        assertEquals(1, count(result, "1. Customer Login"));
        assertTrue(result.contains("Thank you for using 237 Bank!"));
        assertFalse(result.contains("Login successful!"));
    }

    @Test
    public void testFrozenAccountBlocksWithdrawalUntilUnfrozen() {
        customer.getAccounts().get(0).deposit(100);
        String result = runWithInput(
            "2\nadmin1\nadmin123\n4\ncustomer1\n0\n2\n" +   // admin freezes account 0
            "1\ncustomer1\npassword123\n4\n2\n" +             // customer tries to withdraw
            "2\nadmin1\nadmin123\n5\ncustomer1\n0\n2\n" +   // admin unfreezes it
            "1\ncustomer1\npassword123\n4\n30\n2\n" +        // withdrawal works now
            "4\n");

        assertTrue(result.contains("is frozen by the bank, so you cannot withdraw money."));
        assertEquals(70.0, customer.getAccounts().get(0).getBalance(), 0.001);
    }
}
