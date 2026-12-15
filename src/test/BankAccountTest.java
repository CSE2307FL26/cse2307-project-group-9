package test;

import main.BankAccount;
import main.MainMenu;
import main.Transaction;
import main.Customer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.fail;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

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

        assertEquals(history.size(), 2);
        assertEquals(history.get(0).getAmount(), 10, 0.01);
        assertEquals(history.get(1).getAmount(), 20, 0.01);
    }

    @Test
    public void testViewTransactionDate() {
        BankAccount testAccount = new BankAccount(0);

        testAccount.deposit(10);
        testAccount.deposit(20);

        List<Transaction> history = testAccount.getTransactionHistory();

        LocalDate currentDate = LocalDate.now(); 

        assertEquals(history.size(), 2);
        assertEquals(currentDate, history.get(0).getDate());
        assertEquals(currentDate, history.get(1).getDate());
    }

    @Test 
    public void testViewTransactionType() {
        BankAccount testAccount = new BankAccount(0);

        testAccount.deposit(10);
        testAccount.deposit(20);

        List<Transaction> history = testAccount.getTransactionHistory();

        assertEquals(history.size(), 2);
        assertEquals("Deposit", history.get(0).getType());
        assertEquals("Deposit", history.get(1).getType());
    }

    @Test 
    public void testAdditionalAccountCreation() {
        Customer customer = new Customer(); //starts with one bank account
        assertEquals(1, customer.getAccounts().size());

        customer.openAccount();

        assertEquals(2, customer.getAccounts().size());
    }

    @Test
    public void testAdditionalAccountID() {
        Customer customer = new Customer(); //starts with account ID 0
        customer.openAccount();
        customer.openAccount();

        //IDs are assigned in order of creation
        assertEquals(0, customer.getAccounts().get(0).getAccountId());
        assertEquals(1, customer.getAccounts().get(1).getAccountId());
        assertEquals(2, customer.getAccounts().get(2).getAccountId());
    }


    @Test
    public void testCurentBalance(){
        BankAccount testAccount= new BankAccount(0);
        testAccount.deposit(50);
       assertEquals(50,testAccount.getBalance(),0);

      }

     
      @Test 
      public void testGetTransactionType() {
        BankAccount testAccount = new BankAccount(0);
        testAccount.deposit(10);
        List<Transaction> deposits = new ArrayList<>();
        List<Transaction> withdrawals = new ArrayList<>();

        assertEquals(deposits.size(), 1);
        assertEquals(withdrawals.size(), 0);
      }


      @Test
    public void testWouldOverdraw() {
        BankAccount account = new BankAccount(0);
        account.deposit(100);
        assertTrue(account.wouldOverdraw(150));
        assertFalse(account.wouldOverdraw(50));
    }

}
