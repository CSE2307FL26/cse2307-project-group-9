package test;

import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import org.junit.Test;
import main.PasswordManager;

public class PasswordManagerTest {

    private PasswordManager makeManager() throws IOException {
        File f = File.createTempFile("pw", ".txt");
        f.deleteOnExit();
        return new PasswordManager(f.getPath());
    }

    @Test
    public void testChangePassword() throws IOException {
        PasswordManager pm = makeManager();
        pm.addPassword("alice", "old1");
        pm.changePassword("alice", "new1");
        assertTrue(pm.checkLogin("alice", "new1"));
        assertFalse(pm.checkLogin("alice", "old1"));
    }

    @Test
public void testChangeId() throws IOException {
    PasswordManager pm = makeManager();
    pm.addPassword("alice", "pass1");
    assertTrue(pm.changeId("alice", "alice2"));
    assertTrue(pm.checkLogin("alice2", "pass1"));
    assertFalse(pm.accountExists("alice"));
}

@Test
public void testChangeIdTaken() throws IOException {
    PasswordManager pm = makeManager();
    pm.addPassword("alice", "pass1");
    pm.addPassword("bob", "pass2");
    assertFalse(pm.changeId("alice", "bob"));
    assertTrue(pm.checkLogin("alice", "pass1"));   // alice unchanged
}
}