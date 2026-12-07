package bank;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountServiceBlackBTest {


    // Covers valid classes: T1, T4, T6, T8, T10, T12, T14
    @Test
    void T_valid_transfer_allInputsValid_succeeds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 1000);
        assertEquals(TransactionResult.SUCCESS, result);
        assertEquals(6000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(2000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void T2_transfer_negativeAmount_invalidAmount(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", -1000);
        assertEquals(TransactionResult.INVALID_AMOUNT, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void T3_transfer_amountOverLimit_limitExceeded(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 6000);
        assertEquals(TransactionResult.LIMIT_EXCEEDED, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void T5_transfer_sameAccount_sameAccountError(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1001", "1001", 1000);
        assertEquals(TransactionResult.SAME_ACCOUNT, result);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void T7_transfer_sourceNotFound_accountNotFound(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("5656", "1001", 1000);
        assertEquals(TransactionResult.ACCOUNT_NOT_FOUND, result);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void T9_transfer_targetNotFound_targetNotFound(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "5656", 1000);
        assertEquals(TransactionResult.TARGET_NOT_FOUND, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
    }

    @Test
    void T11_transfer_sourceNotVerified_notAllowed() {
        AccountService accountService = new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1002", "1001", 100);
        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, result);
        assertEquals(500, accountService.findAccount("1002").getBalance(), 0.001);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void T13_transfer_targetNotVerified_notAllowed() {
        AccountService accountService = new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1004", 100);
        assertEquals(TransactionResult.TARGET_NOT_ALLOWED, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(200, accountService.findAccount("1004").getBalance(), 0.001);
    }
    @Test
    void T15_transfer_insufficientFunds_fails() {
        AccountService accountService = new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1001", "1005", 1500);
        assertEquals(TransactionResult.INSUFFICIENT_FUNDS, result);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
    }
    @Test
    void BV10_transfer_justBelowZero_invalidAmount(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", -0.01);
        assertEquals(TransactionResult.INVALID_AMOUNT, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void BV11_transfer_zero_invalidAmount(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 0);
        assertEquals(TransactionResult.INVALID_AMOUNT, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void BV12_transfer_justAboveZero_succeeds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 0.01);
        assertEquals(TransactionResult.SUCCESS, result);
        assertEquals(6999.99, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(1000.01, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void BV13_transfer_justBelowLimit_succeeds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 4999.99);
        assertEquals(TransactionResult.SUCCESS, result);
        assertEquals(2000.01, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(5999.99, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void BV14_transfer_exactLimit_succeeds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 5000);
        assertEquals(TransactionResult.SUCCESS, result);
        assertEquals(2000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(6000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void BV15_transfer_justAboveLimit_limitExceeded(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1005", "1001", 5000.01);
        assertEquals(TransactionResult.LIMIT_EXCEEDED, result);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
    }
    @Test
    void BV16_transfer_justBelowBalance_succeeds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1001", "1005", 999.99);
        assertEquals(TransactionResult.SUCCESS, result);
        assertEquals(0.01, accountService.findAccount("1001").getBalance(), 0.001);
        assertEquals(7999.99, accountService.findAccount("1005").getBalance(), 0.001);
    }
    @Test
    void BV17_transfer_exactBalance_succeeds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1001", "1005", 1000);
        assertEquals(TransactionResult.SUCCESS, result);
        assertEquals(0, accountService.findAccount("1001").getBalance(), 0.001);
        assertEquals(8000, accountService.findAccount("1005").getBalance(), 0.001);
    }
    @Test
    void BV18_transfer_justAboveBalance_insufficientFunds(){
        AccountService accountService=new AccountService(SampleData.createRepository());
        TransactionResult result = accountService.transfer("1001", "1005", 1000.01);
        assertEquals(TransactionResult.INSUFFICIENT_FUNDS, result);
        assertEquals(1000, accountService.findAccount("1001").getBalance(), 0.001);
        assertEquals(7000, accountService.findAccount("1005").getBalance(), 0.001);
    }
}