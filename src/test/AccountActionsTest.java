package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.AccountActions;
import main.BankAccount;
import main.Customer;
import main.InputReader;

public class AccountActionsTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private Customer customer;

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        customer = new Customer("customer1", "password123");
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    // Builds actions for the customer whose "keyboard" types the given input
    private AccountActions actionsWithInput(String input) {
        return new AccountActions(customer, new InputReader(new Scanner(input)));
    }

    @Test
    public void testStartsInFirstOpenAccount() {
        customer.openAccount();
        customer.getAccounts().get(0).deposit(5);
        customer.closeAccount(0);

        AccountActions actions = actionsWithInput("");

        assertEquals(1, actions.getCurrentAccount().getAccountId());
    }

    @Test
    public void testDeposit() {
        AccountActions actions = actionsWithInput("25\n");
        actions.performDeposit();

        assertEquals(25.0, actions.getCurrentAccount().getBalance(), 0.001);
    }

    @Test
    public void testDepositAsksAgainForZeroOrLetters() {
        AccountActions actions = actionsWithInput("0\nabc\n-5\n10\n");
        actions.performDeposit();

        assertEquals(10.0, actions.getCurrentAccount().getBalance(), 0.001);
    }

    @Test
    public void testWithdrawWarnsInsteadOfOverdrawing() {
        AccountActions actions = actionsWithInput("20\n50\n");
        actions.performDeposit();
        actions.performWithdraw();

        assertEquals(20.0, actions.getCurrentAccount().getBalance(), 0.001);
        assertTrue(output.toString().contains("Warning: this would overdraw your account."));
        assertTrue(output.toString().contains("Withdrawal cancelled."));
    }

    @Test
    public void testWithdraw() {
        AccountActions actions = actionsWithInput("20\n5\n");
        actions.performDeposit();
        actions.performWithdraw();

        assertEquals(15.0, actions.getCurrentAccount().getBalance(), 0.001);
    }

    @Test
    public void testSwitchAfterClosingAnEarlierAccount() {
        // Accounts 0, 1 and 2, then account 0 is closed. Account 2 must still
        // be selectable even though only 2 accounts are open.
        customer.openAccount();
        customer.openAccount();
        customer.closeAccount(0);

        AccountActions actions = actionsWithInput("2\n");
        actions.switchBankAccounts();

        assertEquals(2, actions.getCurrentAccount().getAccountId());
    }

    @Test
    public void testNewAccountIdIsCorrectAfterClosingOne() {
        customer.openAccount();     // ID 1
        customer.closeAccount(0);

        AccountActions actions = actionsWithInput("");
        actions.makeAdditionalBankAccount();

        assertTrue(output.toString().contains("Made a new account with ID 2"));
    }

    @Test
    public void testTransfer() {
        BankAccount second = customer.openAccount();
        AccountActions actions = actionsWithInput("30\n1\n10\n");
        actions.performDeposit();
        actions.performTransfer();

        assertEquals(20.0, actions.getCurrentAccount().getBalance(), 0.001);
        assertEquals(10.0, second.getBalance(), 0.001);
    }

    @Test
    public void testCloseAccountMovesMoney() {
        BankAccount second = customer.openAccount();
        AccountActions actions = actionsWithInput("30\nyes\n1\n");
        actions.performDeposit();
        actions.performCloseAccount();

        assertFalse(customer.getAccounts().get(0).getStatus());
        assertEquals(30.0, second.getBalance(), 0.001);
        assertSame(second, actions.getCurrentAccount());
    }

    @Test
    public void testCannotCloseOnlyAccount() {
        AccountActions actions = actionsWithInput("");
        actions.performCloseAccount();

        assertTrue(customer.getAccounts().get(0).getStatus());
        assertTrue(output.toString().contains("You cannot close your only open account."));
    }
}
