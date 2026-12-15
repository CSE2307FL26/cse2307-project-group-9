
package test;

import org.junit.Test;
import org.junit.Before;
import static org.junit.jupiter.api.Assertions.*;

import main.Customer;
import main.BankAccount;
import main.Administrator;

public class CustomerTest {

    private Customer customer;
    private Administrator admin;
    private BankAccount account;

    // Runs before every test
    @Before
    public void setUp() {

        customer = new Customer();

        admin = new Administrator("admin1", "admin123");

        account = customer.getAccounts().get(0);
    }

    // ==========================================
    // ACCOUNT CREATION TESTS
    // ==========================================

    @Test
    public void testCustomerCreation() {

        assertEquals(1, customer.getSize());
        assertEquals(0, account.getAccountId());
        assertEquals(0, account.getBalance(), 0.001);
        assertTrue(account.getStatus());
    }

    @Test
    public void testOpenAccount() {

        BankAccount newAccount = customer.openAccount();

        assertEquals(2, customer.getSize());
        assertEquals(1, newAccount.getAccountId());
        assertTrue(newAccount.getStatus());
        assertFalse(newAccount.isFrozen());
    }

    @Test
    public void testOpenMultipleAccounts() {

        customer.openAccount();
        customer.openAccount();

        assertEquals(3, customer.getSize());
        assertEquals(3, customer.getAccounts().size());
    }

    // ==========================================
    // ACCOUNT CLOSURE TESTS
    // ==========================================

    @Test
    public void testCloseAccount() {

        boolean result = customer.closeAccount(0);

        assertTrue(result);
        assertFalse(account.getStatus());
        assertEquals(0, customer.getSize());
    }

    @Test
    public void testCloseAccountWithBalance() {

        account.deposit(100);

        assertTrue(customer.closeAccount(0));

        assertEquals(0, account.getBalance(), 0.001);
        assertFalse(account.getStatus());
    }

    @Test
    public void testCloseNonexistentAccount() {

        assertFalse(customer.closeAccount(99));
        assertEquals(1, customer.getSize());
    }

    @Test
    public void testCloseNegativeAccountID() {

        assertFalse(customer.closeAccount(-1));
        assertEquals(1, customer.getSize());
    }

    @Test
    public void testCloseAlreadyClosedAccount() {

        assertTrue(customer.closeAccount(0));
        assertFalse(customer.closeAccount(0));

        assertEquals(0, customer.getSize());
    }

    // ==========================================
    // TRANSFER TESTS
    // ==========================================

    @Test
    public void testSuccessfulTransfer() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        customer.transfer(account, receiver, 40);

        assertEquals(60, account.getBalance(), 0.001);
        assertEquals(40, receiver.getBalance(), 0.001);
    }

    @Test
    public void testTransferInsufficientFunds() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, receiver, 150);
        });

        assertEquals(100, account.getBalance(), 0.001);
        assertEquals(0, receiver.getBalance(), 0.001);
    }

    @Test
    public void testNegativeTransfer() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, receiver, -50);
        });

        assertEquals(100, account.getBalance(), 0.001);
        assertEquals(0, receiver.getBalance(), 0.001);
    }

    @Test
    public void testZeroTransfer() {

        BankAccount receiver = customer.openAccount();

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, receiver, 0);
        });
    }

    @Test
    public void testTransferToSameAccount() {

        account.deposit(100);

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, account, 50);
        });

        assertEquals(100, account.getBalance(), 0.001);
    }

    @Test
    public void testTransferToClosedAccount() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        customer.closeAccount(receiver.getAccountId());

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, receiver, 50);
        });

        assertEquals(100, account.getBalance(), 0.001);
        assertEquals(0, receiver.getBalance(), 0.001);
    }

    @Test
    public void testTransferFromClosedAccount() {

        BankAccount receiver = customer.openAccount();

        customer.closeAccount(account.getAccountId());

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, receiver, 50);
        });
    }

    // ==========================================
    // PASSWORD CREATION AND LOGIN TESTS
    // ==========================================

    @Test
    public void testCustomerInitiallyHasNoPassword() {

        assertFalse(customer.hasPassword());
        assertNull(customer.getPassword());
    }

    @Test
    public void testCreatePassword() {

        customer.setPassword("password123");

        assertTrue(customer.hasPassword());
        assertEquals("password123", customer.getPassword());
    }

    @Test
    public void testCorrectPassword() {

        customer.setPassword("password123");

        assertTrue(customer.checkPassword("password123"));
    }

    @Test
    public void testIncorrectPassword() {

        customer.setPassword("password123");

        assertFalse(customer.checkPassword("wrongPassword"));
    }

    @Test
    public void testLoginWithoutPassword() {

        assertFalse(customer.checkPassword("password123"));
    }

    @Test
    public void testNullLoginPassword() {

        customer.setPassword("password123");

        assertFalse(customer.checkPassword(null));
    }

    @Test
    public void testValidPassword() {

        assertTrue(Customer.isValidPassword("password123"));
    }

    @Test
    public void testPasswordTooShort() {

        assertFalse(Customer.isValidPassword("abc"));
    }

    @Test
    public void testEmptyPassword() {

        assertFalse(Customer.isValidPassword(""));
    }

    @Test
    public void testNullPassword() {

        assertFalse(Customer.isValidPassword(null));
    }

    @Test
    public void testBlankPassword() {

        assertFalse(Customer.isValidPassword("     "));
    }

    // ==========================================
    // CHANGE PASSWORD TESTS
    // ==========================================

    @Test
    public void testSuccessfulPasswordChange() {

        customer.setPassword("oldPassword123");

        boolean result = customer.changePassword(
            "oldPassword123", "newPassword456"
        );

        assertTrue(result);
        assertTrue(customer.checkPassword("newPassword456"));
    }

    @Test
    public void testIncorrectCurrentPassword() {

        customer.setPassword("oldPassword123");

        boolean result = customer.changePassword(
            "wrongPassword", "newPassword456"
        );

        assertFalse(result);
        assertTrue(customer.checkPassword("oldPassword123"));
    }

    @Test
    public void testNewPasswordTooShort() {

        customer.setPassword("oldPassword123");

        boolean result = customer.changePassword(
            "oldPassword123", "ab"
        );

        assertFalse(result);
        assertTrue(customer.checkPassword("oldPassword123"));
    }

    @Test
    public void testEmptyNewPassword() {

        customer.setPassword("oldPassword123");

        boolean result = customer.changePassword(
            "oldPassword123", ""
        );

        assertFalse(result);
        assertTrue(customer.checkPassword("oldPassword123"));
    }

    @Test
    public void testNullNewPassword() {

        customer.setPassword("oldPassword123");

        boolean result = customer.changePassword(
            "oldPassword123", null
        );

        assertFalse(result);
        assertTrue(customer.checkPassword("oldPassword123"));
    }

    @Test
    public void testLoginWithOldPassword() {

        customer.setPassword("oldPassword123");

        customer.changePassword(
            "oldPassword123", "newPassword456"
        );

        assertFalse(customer.checkPassword("oldPassword123"));
    }

    @Test
    public void testLoginWithNewPassword() {

        customer.setPassword("oldPassword123");

        customer.changePassword(
            "oldPassword123", "newPassword456"
        );

        assertTrue(customer.checkPassword("newPassword456"));
    }

    @Test
    public void testChangePasswordWithoutExistingPassword() {

        boolean result = customer.changePassword(
            null, "newPassword456"
        );

        assertFalse(result);
        assertFalse(customer.hasPassword());
    }

    // ==========================================
    // FROZEN ACCOUNT TESTS
    // ==========================================

    @Test
    public void testCannotCloseFrozenAccount() {

        account.deposit(100);

        admin.freezeAccount(account);

        boolean result = customer.closeAccount(
            account.getAccountId()
        );

        assertFalse(result);
        assertTrue(account.getStatus());
        assertTrue(account.isFrozen());

        assertEquals(100, account.getBalance(), 0.001);
        assertEquals(1, customer.getSize());
    }

    @Test
    public void testCloseAccountAfterUnfreezing() {

        admin.freezeAccount(account);
        admin.unfreezeAccount(account);

        boolean result = customer.closeAccount(
            account.getAccountId()
        );

        assertTrue(result);
        assertFalse(account.getStatus());
        assertEquals(0, customer.getSize());
    }

    @Test
    public void testTransferFromFrozenAccount() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        admin.freezeAccount(account);

        assertThrows(IllegalArgumentException.class, () -> {
            customer.transfer(account, receiver, 50);
        });

        assertEquals(100, account.getBalance(), 0.001);
        assertEquals(0, receiver.getBalance(), 0.001);
    }

    @Test
    public void testTransferIntoFrozenAccount() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        admin.freezeAccount(receiver);

        customer.transfer(account, receiver, 50);

        assertEquals(50, account.getBalance(), 0.001);
        assertEquals(50, receiver.getBalance(), 0.001);
        assertTrue(receiver.isFrozen());
    }

    @Test
    public void testTransferAfterUnfreezing() {

        BankAccount receiver = customer.openAccount();

        account.deposit(100);

        admin.freezeAccount(account);
        admin.unfreezeAccount(account);

        customer.transfer(account, receiver, 50);

        assertEquals(50, account.getBalance(), 0.001);
        assertEquals(50, receiver.getBalance(), 0.001);
        assertFalse(account.isFrozen());
    }
}
