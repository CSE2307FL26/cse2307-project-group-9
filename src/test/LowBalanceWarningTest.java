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
import main.MainMenu;

public class LowBalanceWarningTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private Customer customer;
    private BankAccount account;

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));
        customer = new Customer("customer1", "password123");
        account = customer.getAccounts().get(0);
        account.deposit(100);
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    private AccountActions actionsWithInput(String input) {
        return new AccountActions(customer, new InputReader(new Scanner(input)));
    }

    // ---------- BankAccount ----------

    @Test
    public void testWarningIsOffByDefault() {
        BankAccount fresh = new BankAccount(0);
        assertFalse(fresh.hasLowBalanceWarning());
        assertEquals(0.0, fresh.getLowBalanceLimit(), 0.001);
    }

    @Test
    public void testSetLowBalanceLimit() {
        account.setLowBalanceLimit(50);
        assertTrue(account.hasLowBalanceWarning());
        assertEquals(50.0, account.getLowBalanceLimit(), 0.001);
    }

    @Test
    public void testNegativeLimitIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> account.setLowBalanceLimit(-10));
    }

    @Test
    public void testWouldGoBelowLowBalance() {
        account.setLowBalanceLimit(50);
        assertTrue(account.wouldGoBelowLowBalance(60));   // leaves $40
        assertFalse(account.wouldGoBelowLowBalance(50));  // leaves exactly $50
        assertFalse(account.wouldGoBelowLowBalance(10));  // leaves $90
    }

    @Test
    public void testNoWarningWhenTurnedOff() {
        account.setLowBalanceLimit(50);
        account.setLowBalanceLimit(0);
        assertFalse(account.wouldGoBelowLowBalance(99));
    }

    @Test
    public void testEachAccountHasItsOwnLimit() {
        BankAccount second = customer.openAccount();
        account.setLowBalanceLimit(50);
        assertFalse(second.hasLowBalanceWarning());
    }

    // ---------- Setting it from the menu ----------

    @Test
    public void testCustomerCanSetWarning() {
        actionsWithInput("50\n").setLowBalanceWarning();

        assertEquals(50.0, account.getLowBalanceLimit(), 0.001);
        assertTrue(output.toString().contains("Low-balance warning set to $50.00 for account 0."));
    }

    @Test
    public void testCustomerCanTurnWarningOff() {
        account.setLowBalanceLimit(50);
        actionsWithInput("0\n").setLowBalanceWarning();

        assertFalse(account.hasLowBalanceWarning());
        assertTrue(output.toString().contains("Low-balance warning turned off"));
    }

    @Test
    public void testNegativeOrLettersAskAgain() {
        actionsWithInput("-5\nabc\n25\n").setLowBalanceWarning();

        assertEquals(25.0, account.getLowBalanceLimit(), 0.001);
    }

    // ---------- Withdrawals ----------

    @Test
    public void testWithdrawBelowWarningCanBeCancelled() {
        account.setLowBalanceLimit(50);
        actionsWithInput("60\nno\n").performWithdraw();

        assertEquals(100.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("below your low-balance warning of $50.00"));
        assertTrue(output.toString().contains("Withdrawal cancelled."));
    }

    @Test
    public void testWithdrawBelowWarningCanContinue() {
        account.setLowBalanceLimit(50);
        actionsWithInput("60\nyes\n").performWithdraw();

        assertEquals(40.0, account.getBalance(), 0.001);
    }

    @Test
    public void testWithdrawAboveWarningDoesNotAsk() {
        account.setLowBalanceLimit(50);
        actionsWithInput("20\n").performWithdraw();

        assertEquals(80.0, account.getBalance(), 0.001);
        assertFalse(output.toString().contains("low-balance warning"));
    }

    @Test
    public void testOverdrawStillCancelledWithWarningSet() {
        account.setLowBalanceLimit(50);
        actionsWithInput("150\n").performWithdraw();

        assertEquals(100.0, account.getBalance(), 0.001);
        assertTrue(output.toString().contains("this would overdraw your account"));
    }

    // ---------- Transfers ----------

    @Test
    public void testTransferBelowWarningCanBeCancelled() {
        BankAccount second = customer.openAccount();
        account.setLowBalanceLimit(50);
        actionsWithInput("1\n70\nno\n").performTransfer();

        assertEquals(100.0, account.getBalance(), 0.001);
        assertEquals(0.0, second.getBalance(), 0.001);
        assertTrue(output.toString().contains("Transfer cancelled."));
    }

    @Test
    public void testTransferBelowWarningCanContinue() {
        BankAccount second = customer.openAccount();
        account.setLowBalanceLimit(50);
        actionsWithInput("1\n70\nyes\n").performTransfer();

        assertEquals(30.0, account.getBalance(), 0.001);
        assertEquals(70.0, second.getBalance(), 0.001);
    }

    @Test
    public void testTransferAboveWarningDoesNotAsk() {
        BankAccount second = customer.openAccount();
        account.setLowBalanceLimit(50);
        actionsWithInput("1\n30\n").performTransfer();

        assertEquals(70.0, account.getBalance(), 0.001);
        assertEquals(30.0, second.getBalance(), 0.001);
    }

    // ---------- Full app ----------

    @Test
    public void testSetWarningFromCustomerMenu() {
        MainMenu menu = new MainMenu(customer, new Scanner(
            "1\ncustomer1\npassword123\n" +  // log in
            "12\n40\n" +                     // set warning to $40
            "4\n70\nno\n" +                  // try to withdraw $70, say no
            "2\n4\n"));                      // log out, exit
        menu.run();

        String result = output.toString();
        assertTrue(result.contains("12. Set low-balance warning"));
        assertTrue(result.contains("Low-balance warning set to $40.00"));
        assertTrue(result.contains("Withdrawal cancelled."));
        assertEquals(100.0, account.getBalance(), 0.001);
    }
}
