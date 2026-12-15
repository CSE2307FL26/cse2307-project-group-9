package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import main.Customer;
import main.MainMenu;
import main.PasswordManager;

public class PasswordManagerTest {

    @TempDir
    Path tempDir;

    private String file;
    private final PrintStream originalOut = System.out;

    @BeforeEach
    public void setUp() {
        // Each test gets its own file, so the real passwords.txt is never touched
        file = tempDir.resolve("passwords.txt").toString();
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    public void testAddedLoginCanBeChecked() {
        PasswordManager manager = new PasswordManager(file);
        manager.addPassword("bob", "bobpass");

        assertTrue(manager.accountExists("bob"));
        assertTrue(manager.checkLogin("bob", "bobpass"));
        assertFalse(manager.checkLogin("bob", "wrong"));
        assertFalse(manager.checkLogin("nobody", "bobpass"));
    }

    @Test
    public void testLoginIsSavedToFile() throws Exception {
        new PasswordManager(file).addPassword("bob", "bobpass");

        // A new manager reading the same file still knows about bob
        PasswordManager reloaded = new PasswordManager(file);
        assertTrue(reloaded.checkLogin("bob", "bobpass"));
        assertTrue(Files.readString(Path.of(file)).contains("bob,bobpass"));
    }

    @Test
    public void testMissingFileStartsEmpty() {
        PasswordManager manager = new PasswordManager(file);
        assertTrue(manager.getAllIds().isEmpty());
    }

    @Test
    public void testChangePasswordIsSaved() {
        PasswordManager manager = new PasswordManager(file);
        manager.addPassword("bob", "bobpass");
        manager.changePassword("bob", "newpass");

        PasswordManager reloaded = new PasswordManager(file);
        assertTrue(reloaded.checkLogin("bob", "newpass"));
        assertFalse(reloaded.checkLogin("bob", "bobpass"));
    }

    @Test
    public void testRemoveAccountIsSaved() {
        PasswordManager manager = new PasswordManager(file);
        manager.addPassword("bob", "bobpass");
        manager.addPassword("amy", "amypass");
        manager.removeAccount("bob");

        PasswordManager reloaded = new PasswordManager(file);
        assertFalse(reloaded.accountExists("bob"));
        assertTrue(reloaded.accountExists("amy"));
    }

    @Test
    public void testBadLinesInFileAreSkipped() throws Exception {
        Files.writeString(Path.of(file), "bob,bobpass\n\nbroken line\n,nopassword\namy,amypass\n");

        PasswordManager manager = new PasswordManager(file);

        assertEquals(2, manager.getAllIds().size());
        assertTrue(manager.checkLogin("amy", "amypass"));
    }

    @Test
    public void testInMemoryManagerDoesNotNeedAFile() {
        PasswordManager manager = new PasswordManager(null);
        manager.addPassword("bob", "bobpass");

        assertTrue(manager.checkLogin("bob", "bobpass"));
    }

    @Test
    public void testCreatedCustomerCanLogInAfterRestart() {
        // First run: create bob
        MainMenu firstRun = new MainMenu(new Customer("customer1", "password123"),
            new Scanner("bob\nbobpass\n"), new PasswordManager(file));
        firstRun.createCustomerAccount();

        // Second run reads the same file: bob can log in
        MainMenu secondRun = new MainMenu(new Customer("customer1", "password123"),
            new Scanner("bob\nbobpass\n"), new PasswordManager(file));

        assertNotNull(secondRun.findCustomer("bob"));
        assertTrue(secondRun.customerLogin());
    }

    // ---------- Change password and username (Imaan's tests) ----------

    private PasswordManager makeManager() {
        return new PasswordManager(file);
    }

    @Test
    public void testChangePassword() {
        PasswordManager pm = makeManager();
        pm.addPassword("alice", "old1");
        pm.changePassword("alice", "new1");
        assertTrue(pm.checkLogin("alice", "new1"));
        assertFalse(pm.checkLogin("alice", "old1"));
    }

    @Test
    public void testChangeId() {
        PasswordManager pm = makeManager();
        pm.addPassword("alice", "pass1");
        assertTrue(pm.changeId("alice", "alice2"));
        assertTrue(pm.checkLogin("alice2", "pass1"));
        assertFalse(pm.accountExists("alice"));
    }

    @Test
    public void testChangeIdTaken() {
        PasswordManager pm = makeManager();
        pm.addPassword("alice", "pass1");
        pm.addPassword("bob", "pass2");
        assertFalse(pm.changeId("alice", "bob"));
        assertTrue(pm.checkLogin("alice", "pass1"));   // alice unchanged
    }

    @Test
    public void testChangeIdIsSaved() {
        makeManager().addPassword("alice", "pass1");
        makeManager().changeId("alice", "alice2");

        PasswordManager reloaded = makeManager();
        assertTrue(reloaded.checkLogin("alice2", "pass1"));
        assertFalse(reloaded.accountExists("alice"));
    }

    @Test
    public void testSavedUsernameCannotBeTakenAgain() {
        new PasswordManager(file).addPassword("bob", "bobpass");

        // "bob" is taken, so the user is asked again and picks "bobby"
        MainMenu menu = new MainMenu(new Customer("customer1", "password123"),
            new Scanner("bob\nbobby\nsecret\n"), new PasswordManager(file));
        Customer created = menu.createCustomerAccount();

        assertEquals("bobby", created.getUsername());
    }
}
