package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import main.BankAccount;
import main.Customer;
import main.InputReader;
import main.MainMenu;
import main.PasswordManager;
import main.SettingsMenu;

public class SettingsMenuTest {

    @TempDir
    Path tempDir;

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private String file;
    private PasswordManager passwordManager;
    private List<Customer> customers;
    private Customer alice;

    @BeforeEach
    public void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output));

        // alice is a saved login; customer1 is only in memory
        file = tempDir.resolve("passwords.txt").toString();
        passwordManager = new PasswordManager(file);
        passwordManager.addPassword("alice", "alicepw");

        alice = new Customer("alice", "alicepw");
        customers = new ArrayList<>();
        customers.add(new Customer("customer1", "password123"));
        customers.add(alice);
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    private SettingsMenu settingsWithInput(String input) {
        return new SettingsMenu(passwordManager, new InputReader(new Scanner(input)), customers);
    }

    // ---------- Change password ----------

    @Test
    public void testChangePassword() {
        settingsWithInput("alicepw\nnewpass\n").changePassword(alice);

        assertTrue(alice.login("alice", "newpass"));
        assertFalse(alice.login("alice", "alicepw"));
        assertTrue(output.toString().contains("Password changed."));
    }

    @Test
    public void testChangedPasswordIsSaved() {
        settingsWithInput("alicepw\nnewpass\n").changePassword(alice);

        assertTrue(new PasswordManager(file).checkLogin("alice", "newpass"));
    }

    @Test
    public void testWrongCurrentPasswordChangesNothing() {
        settingsWithInput("wrong\n").changePassword(alice);

        assertTrue(alice.login("alice", "alicepw"));
        assertTrue(output.toString().contains("Incorrect password. No changes made."));
    }

    @Test
    public void testShortNewPasswordAsksAgain() {
        settingsWithInput("alicepw\nab\nnewpass\n").changePassword(alice);

        assertTrue(alice.login("alice", "newpass"));
    }

    @Test
    public void testDefaultCustomerCanChangePassword() {
        Customer customer1 = customers.get(0);
        settingsWithInput("password123\nnewpass\n").changePassword(customer1);

        assertTrue(customer1.login("customer1", "newpass"));
    }

    // ---------- Change username ----------

    @Test
    public void testChangeUsername() {
        String result = settingsWithInput("alice2\n").changeUsername(alice);

        assertEquals("alice2", result);
        assertTrue(alice.login("alice2", "alicepw"));
        assertTrue(output.toString().contains("Username changed to alice2"));
    }

    @Test
    public void testChangedUsernameIsSaved() {
        settingsWithInput("alice2\n").changeUsername(alice);

        PasswordManager reloaded = new PasswordManager(file);
        assertTrue(reloaded.checkLogin("alice2", "alicepw"));
        assertFalse(reloaded.accountExists("alice"));
    }

    @Test
    public void testUsernameOfInMemoryCustomerIsTaken() {
        // customer1 is not in the file, but is still taken
        String result = settingsWithInput("customer1\n").changeUsername(alice);

        assertEquals("alice", result);
        assertEquals("alice", alice.getUsername());
        assertTrue(output.toString().contains("That username is taken. No changes made."));
    }

    // ---------- Full app ----------

    @Test
    public void testLogInWithNewDetailsAfterChanging() {
        MainMenu menu = new MainMenu(new Customer("customer1", "password123"), new Scanner(
            "1\nalice\nalicepw\n" +   // log in as alice
            "13\nalicepw\nnewpass\n" + // change password
            "14\nalice2\n" +           // change username
            "2\n" +                    // log out
            "1\nalice2\nnewpass\n" +   // log in with the new details
            "2\n4\n"), new PasswordManager(file));
        menu.run();

        String result = output.toString();
        assertTrue(result.contains("13. Change password"));
        assertTrue(result.contains("14. Change username"));
        assertTrue(result.contains("Welcome to 237 Bank, alice2!"));
    }

    // ---------- Low-balance warning ----------

    @Test
    public void testSetLowBalanceWarning() {
        BankAccount account = alice.getAccounts().get(0);
        settingsWithInput("50\n").setLowBalanceWarning(account);

        assertEquals(50.0, account.getLowBalanceLimit(), 0.001);
        assertTrue(output.toString().contains("Low-balance warning set to $50.00 for account 0."));
    }

    @Test
    public void testTurnLowBalanceWarningOff() {
        BankAccount account = alice.getAccounts().get(0);
        account.setLowBalanceLimit(50);
        settingsWithInput("0\n").setLowBalanceWarning(account);

        assertFalse(account.hasLowBalanceWarning());
        assertTrue(output.toString().contains("Low-balance warning turned off"));
    }

    @Test
    public void testLowBalanceWarningAsksAgainForBadAmount() {
        BankAccount account = alice.getAccounts().get(0);
        settingsWithInput("-5\nabc\n25\n").setLowBalanceWarning(account);

        assertEquals(25.0, account.getLowBalanceLimit(), 0.001);
    }
}
