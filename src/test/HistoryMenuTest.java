package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.Administrator;
import main.BankAccount;
import main.Customer;
import main.HistoryMenu;
import main.InputReader;

public class HistoryMenuTest {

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
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    // Builds a history menu whose "keyboard" types the given input
    private HistoryMenu historyWithInput(String input) {
        return new HistoryMenu(customer, new InputReader(new Scanner(input)));
    }

    @Test
    public void testEmptyTransactionHistory() {
        historyWithInput("").showTransactionHistory(account);

        assertTrue(output.toString().contains("No transaction history"));
    }

    @Test
    public void testTransactionHistoryShowsMoneyInAndOut() {
        account.deposit(100);
        account.withdraw(40);

        historyWithInput("").showTransactionHistory(account);

        assertTrue(output.toString().contains("Deposit | +$100.00"));
        assertTrue(output.toString().contains("Withdrawal | -$40.00"));
    }

    @Test
    public void testSearchShowsOnlyChosenType() {
        account.deposit(100);
        account.withdraw(40);

        historyWithInput("2\n").searchTransactionHistoryByType(account);   // 2 = Withdrawal

        String result = output.toString();
        assertTrue(result.contains("Withdrawal transactions:"));
        assertTrue(result.contains("$40.00"));
        assertFalse(result.contains("$100.00"));
    }

    @Test
    public void testSearchWithNoMatches() {
        account.deposit(100);

        historyWithInput("4\n").searchTransactionHistoryByType(account);   // 4 = Fee

        assertTrue(output.toString().contains("No transactions of this type"));
    }

    @Test
    public void testSearchAsksAgainForBadChoice() {
        account.addInterestPayment(5);

        historyWithInput("9\n3\n").searchTransactionHistoryByType(account);   // 9 is not a choice

        assertTrue(output.toString().contains("Interest transactions:"));
        assertTrue(output.toString().contains("$5.00"));
    }

    @Test
    public void testAccountHistoryShowsCurrentAndClosedAccounts() {
        BankAccount second = customer.openAccount();
        customer.openAccount();
        customer.closeAccount(2);

        historyWithInput("").showAccountHistory(second);

        String result = output.toString();
        assertTrue(result.contains("Account ID: 1   [CURRENT ACCOUNT]"));
        assertTrue(result.contains("Status: Closed"));
    }

    @Test
    public void testCompleteHistoryIncludesEveryAccount() {
        account.deposit(10);
        customer.openAccount().deposit(20);

        historyWithInput("").showCompleteBankingHistory(account);

        String result = output.toString();
        assertTrue(result.contains("+$10.00"));
        assertTrue(result.contains("+$20.00"));
    }

    @Test
    public void testAccountHistoryShowsFrozenAccount() {
        new Administrator("admin1", "admin123").freezeAccount(account);

        historyWithInput("").showAccountHistory(account);

        assertTrue(output.toString().contains("Status: Frozen"));
    }
}
