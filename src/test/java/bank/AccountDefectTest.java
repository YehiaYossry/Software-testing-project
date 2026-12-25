package bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class AccountDefectTest {
    @Test
    void D6_deposit_Suspended_fails(){
        Account account = new Account (1000,"Suspended");
        boolean result = account.deposit(500);
        assertFalse(result);
        assertEquals(1000,account.getBalance(),0.001);
    }
    @Test
    void D5_deposit_Unverified_fails(){
        Account account = new Account (1000,"Unverified");
        boolean result = account.deposit(500);
        assertFalse(result);
        assertEquals(1000,account.getBalance(),0.001);
    }



    @Test
    void W3_BV05_withdraw_zero_fails(){
        Account account = new Account (1000,"Verified");
        boolean result = account.withdraw(0);
        assertFalse(result);
        assertEquals(1000,account.getBalance(),0.001);
    }
    @Test
    void W4_withdraw_negative_fails(){
        Account account= new Account(2000,"Verified");
        boolean result= account.withdraw(-500);

        assertFalse(result);
        assertEquals(2000,account.getBalance(),0.001);
    }
    @Test
    void W6_withdraw_Unverified_fails(){
        Account account= new Account(2000,"Unverified");
        boolean result= account.withdraw(500);
        assertFalse(result);
        assertEquals(2000,account.getBalance(),0.001);
    }
    @Test
    void BV04_withdraw_justBelowZero_fails(){
        Account account=new Account(1000,"Verified");
        boolean result=account.withdraw(-0.01);
        assertFalse(result);
        assertEquals(1000,account.getBalance(),0.001);
    }

}