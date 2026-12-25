package bank;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AccountWhiteBoxTest {

    // ---------- deposit() ----------

    @Test
    void awb01_depositClosed() {
        // Path P1: Closed -> return false
        Account acc = new Account(1000, "Closed");
        assertFalse(acc.deposit(100));
        assertEquals(1000, acc.getBalance());
    }

    @Test
    void awb02_depositZero() {
        // Path P1: amount <= 0 -> return false
        Account acc = new Account(1000, "Verified");
        assertFalse(acc.deposit(0));
        assertEquals(1000, acc.getBalance());
    }

    @Test
    void awb03_depositNegative() {
        // Path P1: amount <= 0 -> return false
        Account acc = new Account(1000, "Verified");
        assertFalse(acc.deposit(-100));
        assertEquals(1000, acc.getBalance());
    }

    @Test
    void awb04_depositValid() {
        // Path P2: valid -> balance increases
        Account acc = new Account(1000, "Verified");
        assertTrue(acc.deposit(100));
        assertEquals(1100, acc.getBalance());
    }

    @Test
    void awb05_depositSuspended() {
        // Path P2: no Suspended check in deposit() -> succeeds (bug)
        Account acc = new Account(1000, "Suspended");
        assertTrue(acc.deposit(100));
        assertEquals(1100, acc.getBalance());
    }

    // ---------- withdraw() ----------

    @Test
    void awb06_withdrawClosed() {
        // Path P1: Closed -> return false
        Account acc = new Account(1000, "Closed");
        assertFalse(acc.withdraw(100));
        assertEquals(1000, acc.getBalance());
    }

    @Test
    void awb07_withdrawSuspended() {
        // Path P1: Suspended -> return false
        Account acc = new Account(1000, "Suspended");
        assertFalse(acc.withdraw(100));
        assertEquals(1000, acc.getBalance());
    }

    @Test
    void awb08_withdrawOverdraft() {
        // Path P2: amount > balance -> return false
        Account acc = new Account(1000, "Verified");
        assertFalse(acc.withdraw(1500));
        assertEquals(1000, acc.getBalance());
    }

    @Test
    void awb09_withdrawAllBalance() {
        // Path P3: amount == balance -> allowed
        Account acc = new Account(1000, "Verified");
        assertTrue(acc.withdraw(1000));
        assertEquals(0, acc.getBalance());
    }

    @Test
    void awb10_withdrawValid() {
        // Path P3: valid -> balance decreases
        Account acc = new Account(1000, "Verified");
        assertTrue(acc.withdraw(100));
        assertEquals(900, acc.getBalance());
    }
}
