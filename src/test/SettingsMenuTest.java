package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Scanner;

import org.junit.jupiter.api.Test;

import main.Customer;
import main.InputReader;
import main.PasswordManager;
import main.SettingsMenu;

public class SettingsMenuTest {

    // Builds a SettingsMenu for a customer that reads the given typed input
    private SettingsMenu makeMenu(Customer customer, PasswordManager pm, String typed) {
        return new SettingsMenu(customer, pm, new InputReader(new Scanner(typed)));
    }

    @Test
    public void testChangePassword() {
        Customer alice = new Customer("alice", "old1");
        PasswordManager pm = new PasswordManager(null);   // in memory, no file
        pm.addPassword("alice", "old1");

        assertTrue(makeMenu(alice, pm, "old1\nnew1\n").changePassword());

        assertTrue(alice.login("alice", "new1"));
        assertFalse(alice.login("alice", "old1"));
        assertTrue(pm.checkLogin("alice", "new1"));
    }

    @Test
    public void testChangePasswordWrongCurrentPassword() {
        Customer alice = new Customer("alice", "old1");
        PasswordManager pm = new PasswordManager(null);
        pm.addPassword("alice", "old1");

        assertFalse(makeMenu(alice, pm, "wrong\n").changePassword());

        assertTrue(alice.login("alice", "old1"));   // unchanged
        assertTrue(pm.checkLogin("alice", "old1"));
    }

    @Test
    public void testChangePasswordTooShortAsksAgain() {
        Customer alice = new Customer("alice", "old1");
        PasswordManager pm = new PasswordManager(null);
        pm.addPassword("alice", "old1");

        // "ab" is too short, so the next entry is used
        assertTrue(makeMenu(alice, pm, "old1\nab\nnew1\n").changePassword());

        assertTrue(alice.login("alice", "new1"));
    }

    @Test
    public void testChangeUsername() {
        Customer alice = new Customer("alice", "pass1");
        PasswordManager pm = new PasswordManager(null);
        pm.addPassword("alice", "pass1");

        assertTrue(makeMenu(alice, pm, "alice2\n").changeUsername());

        assertEquals("alice2", alice.getUsername());
        assertTrue(alice.login("alice2", "pass1"));
        assertTrue(pm.checkLogin("alice2", "pass1"));
        assertFalse(pm.accountExists("alice"));
    }

    @Test
    public void testChangeUsernameTaken() {
        Customer alice = new Customer("alice", "pass1");
        PasswordManager pm = new PasswordManager(null);
        pm.addPassword("alice", "pass1");
        pm.addPassword("bob", "pass2");

        assertFalse(makeMenu(alice, pm, "bob\n").changeUsername());

        assertEquals("alice", alice.getUsername());   // unchanged
        assertTrue(pm.checkLogin("alice", "pass1"));
    }
}
