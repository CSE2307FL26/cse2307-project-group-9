package test;

import org.junit.Test;
import static org.junit.jupiter.api.Assertions.*;

import main.Administrator;
import main.BankAccount;
import main.Transaction;
import main.Customer;


public class AdministratorTest {

    @Test
    public void testSuccessfulLogin() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        assertTrue(admin.login("admin1", "admin123"));
    }

    @Test
    public void testIncorrectUsername() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        assertFalse(admin.login("wrong", "admin123"));
    }

    @Test
    public void testIncorrectPassword() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        assertFalse(admin.login("admin1", "wrong"));
    }

    @Test
    public void testAddInterestPayment() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        BankAccount account = new BankAccount(1);
        account.deposit(1000);

        admin.addInterest(account, 50);

        assertEquals(1050, account.getBalance(), 0.001);
    }

    @Test
    public void testInterestPaymentIsRecorded() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        BankAccount account = new BankAccount(1);

        admin.addInterest(account, 25);

        assertEquals(1, account.getTransactionHistory().size());

        Transaction transaction =
            account.getTransactionHistory().get(0);

        assertEquals("Interest", transaction.getType());
        assertEquals(25, transaction.getAmount(), 0.001);
    }

    @Test
    public void testInvalidInterestPayment() {
        Administrator admin =
            new Administrator("admin1", "admin123");

        BankAccount account = new BankAccount(1);

        assertThrows(IllegalArgumentException.class, () -> {
            admin.addInterest(account, -50);
        });

        assertEquals(0, account.getBalance(), 0.001);
    }

    // Collecting fees
@Test
public void testCollectFee() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(1000);

    admin.collectFee(account, 50);

    assertEquals(950, account.getBalance(), 0.001);
    }

@Test
public void testFeeIsRecorded() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(1000);

    admin.collectFee(account, 25);

    assertEquals(2, account.getTransactionHistory().size());

    Transaction transaction =
        account.getTransactionHistory().get(1);

    assertEquals("Fee", transaction.getType());
    assertEquals(25, transaction.getAmount(), 0.001);
    assertEquals(1, transaction.getID());
    }

@Test
public void testNegativeFee() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(100);

    assertThrows(IllegalArgumentException.class, () -> {
        admin.collectFee(account, -25);
    });

    assertEquals(100, account.getBalance(), 0.001);
    assertEquals(1, account.getTransactionHistory().size());
}

@Test
public void testZeroFee() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(100);

    assertThrows(IllegalArgumentException.class, () -> {
        admin.collectFee(account, 0);
    });

    assertEquals(100, account.getBalance(), 0.001);
    assertEquals(1, account.getTransactionHistory().size());
}

@Test
public void testFeeWithInsufficientFunds() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(20);

    assertThrows(IllegalArgumentException.class, () -> {
        admin.collectFee(account, 50);
    });

    assertEquals(20, account.getBalance(), 0.001);
    assertEquals(1, account.getTransactionHistory().size());
}

@Test
public void testFeeOnNullAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    assertThrows(IllegalArgumentException.class, () -> {
        admin.collectFee(null, 25);
    });
}

@Test
public void testFeeOnClosedAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(100);
    account.setBankStatus(false);

    assertThrows(IllegalArgumentException.class, () -> {
        admin.collectFee(account, 25);
    });

    assertEquals(100, account.getBalance(), 0.001);
    assertEquals(1, account.getTransactionHistory().size());
}

@Test
public void testFeeEqualToBalance() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(50);

    admin.collectFee(account, 50);

    assertEquals(0, account.getBalance(), 0.001);
}

// Tests for freezing and unfreezing accounts
@Test
public void testFreezeAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);

    admin.freezeAccount(account);

    assertTrue(account.isFrozen());
    assertTrue(account.getStatus());
}

@Test
public void testUnfreezeAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);

    admin.freezeAccount(account);
    admin.unfreezeAccount(account);

    assertFalse(account.isFrozen());
}

@Test
public void testWithdrawalFromFrozenAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(100);

    admin.freezeAccount(account);

    assertThrows(IllegalArgumentException.class, () -> {
        account.withdraw(50);
    });

    assertEquals(100, account.getBalance(), 0.001);
    assertEquals(1, account.getTransactionHistory().size());
}

@Test
public void testTransferFromFrozenAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    Customer customer = new Customer();

    BankAccount sender = new BankAccount(1);
    BankAccount receiver = new BankAccount(2);

    sender.deposit(100);

    admin.freezeAccount(sender);

    assertThrows(IllegalArgumentException.class, () -> {
        customer.transfer(sender, receiver, 50);
    });

    assertEquals(100, sender.getBalance(), 0.001);
    assertEquals(0, receiver.getBalance(), 0.001);
}

@Test
public void testDepositIntoFrozenAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);

    admin.freezeAccount(account);

    account.deposit(100);

    assertEquals(100, account.getBalance(), 0.001);
    assertTrue(account.isFrozen());
}

@Test
public void testWithdrawalAfterUnfreezing() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(100);

    admin.freezeAccount(account);
    admin.unfreezeAccount(account);

    account.withdraw(50);

    assertEquals(50, account.getBalance(), 0.001);
}

@Test
public void testFreezeClosedAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.setBankStatus(false);

    assertThrows(IllegalArgumentException.class, () -> {
        admin.freezeAccount(account);
    });

    assertFalse(account.isFrozen());
}

@Test
public void testUnfreezeClosedAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.setBankStatus(false);

    assertThrows(IllegalArgumentException.class, () -> {
        admin.unfreezeAccount(account);
    });
}

@Test
public void testBalanceUnchangedAfterFreezing() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    BankAccount account = new BankAccount(1);
    account.deposit(500);

    admin.freezeAccount(account);

    assertEquals(500, account.getBalance(), 0.001);

    admin.unfreezeAccount(account);

    assertEquals(500, account.getBalance(), 0.001);
}

@Test
public void testFreezeNullAccount() {
    Administrator admin =
        new Administrator("admin1", "admin123");

    assertThrows(IllegalArgumentException.class, () -> {
        admin.freezeAccount(null);
    });

    assertThrows(IllegalArgumentException.class, () -> {
        admin.unfreezeAccount(null);
    });
}


}