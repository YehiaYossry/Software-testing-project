package bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    @Test
    void D1_D4_deposit_validAmountVerified_succeeds() {
        Account account = new Account(2500, "Verified");
        boolean result = account.deposit(500);
        assertTrue(result);
        assertEquals(3000, account.getBalance(), 0.001);

    }

    @Test
    void D2_BV02_deposit_zero_fails() {

        Account account = new Account(1000, "Verified");
        boolean result = account.deposit(0);
        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    @Test
    void D3_deposit_negative_fails() {

        Account account = new Account(1000, "Verified");
        boolean result = account.deposit(-50);
        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    @Test
    void D7_deposit_Closed_fails() {
        Account account = new Account(1000, "Closed");
        boolean result = account.deposit(500);
        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }


    @Test
    void W1_W5_withdraw_validAmountVerified_succeeds() {
        Account account = new Account(2000, "Verified");
        boolean result = account.withdraw(500);
        assertTrue(result);
        assertEquals(1500, account.getBalance(), 0.001);
    }

    @Test
    void W2_withdraw_amount_higher_fails() {
        Account account = new Account(2000, "Verified");
        boolean result = account.withdraw(2500);
        assertFalse(result);
        assertEquals(2000, account.getBalance(), 0.001);
    }

    @Test
    void W7_suspended_fails() {
        Account account = new Account(2000, "Suspended");
        boolean result = account.withdraw(500);
        assertFalse(result);
        assertEquals(2000, account.getBalance(), 0.001);
    }

    @Test
    void W8_closed_fails() {
        Account account = new Account(2000, "Closed");
        boolean result = account.withdraw(500);
        assertFalse(result);
        assertEquals(2000, account.getBalance(), 0.001);
    }

    @Test
    void BV01_deposit_justBelowZero_fails() {
        Account account = new Account(1000, "Verified");
        boolean result = account.deposit(-0.01);
        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }

    @Test
    void BV03_deposit_justAboveZero_succeeds() {
        Account account = new Account(1000, "Verified");
        boolean result = account.deposit(0.01);
        assertTrue(result);
        assertEquals(1000.01, account.getBalance(), 0.001);
    }

    @Test
    void BV06_withdraw_justAboveZero_succeeds() {
        Account account = new Account(1000, "Verified");
        boolean result = account.withdraw(0.01);
        assertTrue(result);
        assertEquals(999.99, account.getBalance(), 0.001);
    }

    @Test
    void BV07_withdraw_justBelowBalance_succeeds() {
        Account account = new Account(1000, "Verified");
        boolean result = account.withdraw(999.99);
        assertTrue(result);
        assertEquals(0.01, account.getBalance(), 0.001);
    }

    @Test
    void BV08_withdraw_exactBalance_succeeds() {
        Account account = new Account(1000, "Verified");
        boolean result = account.withdraw(1000);
        assertTrue(result);
        assertEquals(0, account.getBalance(), 0.001);
    }

    @Test
    void BV09_withdraw_justAboveBalance_fails() {
        Account account = new Account(1000, "Verified");
        boolean result = account.withdraw(1000.01);
        assertFalse(result);
        assertEquals(1000, account.getBalance(), 0.001);
    }


}