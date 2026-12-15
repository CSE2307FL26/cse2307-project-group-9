package test;

import main.Administrator;
import main.BankAccount;
import main.Transaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.Test;

public class BankAccountTest {

    @Test
    public void testDeposit() {
        BankAccount testAccount = new BankAccount(0);
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidDeposit() {
        BankAccount testAccount = new BankAccount(0);
        try {
            testAccount.deposit(-50);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testWithdraw() {
        BankAccount testAccount = new BankAccount(0);
        testAccount.deposit(100);
        testAccount.withdraw(40);
        assertEquals(60, testAccount.getBalance(), 0.001);
    }

    @Test
    public void testInvalidWithdraw() {
        BankAccount testAccount = new BankAccount(0);
        testAccount.deposit(50);

        try {
            testAccount.withdraw(60);   // more than balance
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        try {
            testAccount.withdraw(-1);   // negative
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        try {
            testAccount.withdraw(0);    // zero
            fail();
        } catch (IllegalArgumentException e) {
            // test passes
        }

        assertEquals(50, testAccount.getBalance(), 0.001);   // balance unchanged
    }

    // Withdrawal gets recorded in the history
    @Test
    public void testWithdrawAddsTransaction() {
        BankAccount account = new BankAccount(0);
        account.deposit(100);
        account.withdraw(40);
        assertEquals(1, account.getType("Withdrawal").size());
    }

    @Test
    public void testViewTransactionDeposit() {
        BankAccount testAccount = new BankAccount(0);

        testAccount.deposit(10);
        testAccount.deposit(20);

        List<Transaction> history = testAccount.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals(10, history.get(0).getAmount(), 0.01);
        assertEquals(20, history.get(1).getAmount(), 0.01);
    }

    @Test
    public void testViewTransactionDate() {
        BankAccount testAccount = new BankAccount(0);

        testAccount.deposit(10);
        testAccount.deposit(20);

        List<Transaction> history = testAccount.getTransactionHistory();

        LocalDate currentDate = LocalDate.now(); 

        assertEquals(2, history.size());
        assertEquals(currentDate, history.get(0).getDate());
        assertEquals(currentDate, history.get(1).getDate());
    }

    @Test 
    public void testViewTransactionType() {
        BankAccount testAccount = new BankAccount(0);

        testAccount.deposit(10);
        testAccount.deposit(20);

        List<Transaction> history = testAccount.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals("Deposit", history.get(0).getType());
        assertEquals("Deposit", history.get(1).getType());
    }

    @Test
    public void testCurrentBalance() {
        BankAccount testAccount = new BankAccount(0);
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.001);
    }

    // getType should return only the transactions of the type asked for
    @Test
    public void testGetTypeReturnsOnlyMatchingTransactions() {
        BankAccount testAccount = new BankAccount(0);
        testAccount.deposit(100);
        testAccount.deposit(50);
        testAccount.withdraw(30);
        testAccount.addInterestPayment(5);

        List<Transaction> deposits = testAccount.getType("Deposit");
        assertEquals(2, deposits.size());
        assertEquals(100, deposits.get(0).getAmount(), 0.01);
        assertEquals(50, deposits.get(1).getAmount(), 0.01);

        assertEquals(1, testAccount.getType("Withdrawal").size());
        assertEquals(1, testAccount.getType("Interest").size());
        assertEquals(0, testAccount.getType("Fee").size());
    }

    @Test
    public void testWouldOverdraw() {
        BankAccount account = new BankAccount(0);
        account.deposit(100);
        assertTrue(account.wouldOverdraw(150));
        assertFalse(account.wouldOverdraw(50));
    }

    // ---------- Interest payments ----------

    @Test
    public void testAddInterestPayment() {
        BankAccount account = new BankAccount(1);
        account.deposit(1000);
        account.addInterestPayment(50);

        assertEquals(1050, account.getBalance(), 0.001);
    }

    @Test
    public void testAddInterestToZeroBalance() {
        BankAccount account = new BankAccount(1);

        account.addInterestPayment(25);

        assertEquals(25, account.getBalance(), 0.001);
    }

    @Test
    public void testMultipleInterestPayments() {
        BankAccount account = new BankAccount(1);

        account.deposit(1000);
        account.addInterestPayment(25);
        account.addInterestPayment(15);

        assertEquals(1040, account.getBalance(), 0.001);
    }

    @Test
    public void testZeroInterestPayment() {
        BankAccount account = new BankAccount(1);

        assertThrows(IllegalArgumentException.class, () -> {
            account.addInterestPayment(0);
        });

        assertEquals(0, account.getBalance(), 0.001);
    }

    @Test
    public void testNegativeInterestPayment() {
        BankAccount account = new BankAccount(1);

        assertThrows(IllegalArgumentException.class, () -> {
            account.addInterestPayment(-50);
        });

        assertEquals(0, account.getBalance(), 0.001);
    }

    @Test
    public void testInterestPaymentTransactionHistory() {
        BankAccount account = new BankAccount(1);

        account.deposit(1000);
        account.addInterestPayment(50);

        assertEquals(2, account.getTransactionHistory().size());

        Transaction interestTransaction =
            account.getTransactionHistory().get(1);

        assertEquals("Interest", interestTransaction.getType());
        assertEquals(50, interestTransaction.getAmount(), 0.001);
    }

    // ---------- Low-balance warning ----------

    @Test
    public void testWarningIsOffByDefault() {
        BankAccount account = new BankAccount(0);
        assertFalse(account.hasLowBalanceWarning());
        assertEquals(0.0, account.getLowBalanceLimit(), 0.001);
    }

    @Test
    public void testSetLowBalanceLimit() {
        BankAccount account = new BankAccount(0);
        account.setLowBalanceLimit(50);
        assertTrue(account.hasLowBalanceWarning());
        assertEquals(50.0, account.getLowBalanceLimit(), 0.001);
    }

    @Test
    public void testNegativeLowBalanceLimitIsRejected() {
        BankAccount account = new BankAccount(0);
        assertThrows(IllegalArgumentException.class, () -> account.setLowBalanceLimit(-10));
    }

    @Test
    public void testWouldGoBelowLowBalance() {
        BankAccount account = new BankAccount(0);
        account.deposit(100);
        account.setLowBalanceLimit(50);
        assertTrue(account.wouldGoBelowLowBalance(60));   // leaves $40
        assertFalse(account.wouldGoBelowLowBalance(50));  // leaves exactly $50
        assertFalse(account.wouldGoBelowLowBalance(10));  // leaves $90
    }

    @Test
    public void testNoLowBalanceWarningWhenTurnedOff() {
        BankAccount account = new BankAccount(0);
        account.deposit(100);
        account.setLowBalanceLimit(50);
        account.setLowBalanceLimit(0);
        assertFalse(account.hasLowBalanceWarning());
        assertFalse(account.wouldGoBelowLowBalance(99));
    }

    @Test
    public void testEachAccountHasItsOwnLowBalanceLimit() {
        BankAccount first = new BankAccount(0);
        BankAccount second = new BankAccount(1);
        first.setLowBalanceLimit(50);
        assertFalse(second.hasLowBalanceWarning());
    }

    // ---------- Frozen accounts ----------

    @Test
    public void testNewAccountIsNotFrozen() {
        assertFalse(new BankAccount(0).isFrozen());
    }

    @Test
    public void testWithdrawalFromFrozenAccount() {
        BankAccount account = new BankAccount(1);
        account.deposit(100);
        new Administrator("admin1", "admin123").freezeAccount(account);

        assertThrows(IllegalArgumentException.class, () -> account.withdraw(50));
        assertEquals(100, account.getBalance(), 0.001);
    }

    @Test
    public void testDepositIntoFrozenAccount() {
        BankAccount account = new BankAccount(1);
        new Administrator("admin1", "admin123").freezeAccount(account);

        account.deposit(100);

        assertEquals(100, account.getBalance(), 0.001);
        assertTrue(account.isFrozen());
    }

    @Test
    public void testWithdrawalAfterUnfreezing() {
        Administrator admin = new Administrator("admin1", "admin123");
        BankAccount account = new BankAccount(1);
        account.deposit(100);

        admin.freezeAccount(account);
        admin.unfreezeAccount(account);
        account.withdraw(50);

        assertEquals(50, account.getBalance(), 0.001);
    }
}
