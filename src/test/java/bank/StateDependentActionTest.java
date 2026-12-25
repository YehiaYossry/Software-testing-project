package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StateDependentActionTest {

    private AccountService service;
    private InMemoryAccountRepository repository;

    @BeforeEach
    void setUp() {

        repository = new InMemoryAccountRepository();
        service = new AccountService(repository);

        service.openAccount("12345", "John", "123", 1000);   // starts Unverified, balance 1000
    }

    @Test
    void Verified_Deposit_Allowed() {

        service.verify("12345");
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.SUCCESS, service.deposit("12345", 200));
        assertEquals(1200, service.findAccount("12345").getBalance());
    }
    @Test
    void Verified_Withdraw_Allowed() {

        service.verify("12345");
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.SUCCESS, service.withdraw("12345", 200));
        assertEquals(800, service.findAccount("12345").getBalance());
    }
    @Test
    void Verified_Transfer_Allowed() {

        service.verify("12345");
        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.SUCCESS, service.transfer("12345", "67890", 200));
        assertEquals(800, service.findAccount("12345").getBalance());
        assertEquals(700, service.findAccount("67890").getBalance());
    }
    @Test
    void Verified_Receive_Allowed() {

        service.verify("12345");
        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.SUCCESS, service.transfer("67890", "12345", 200));
        assertEquals(1200, service.findAccount("12345").getBalance());
        assertEquals(300, service.findAccount("67890").getBalance());
    }
    @Test
    void Unverified_Deposit_NotAllowed() {

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.deposit("12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
    }
    @Test
    void Unverified_withdraw_NotAllowed() {

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.withdraw("12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
    }
    @Test
    void UNverified_Transfer_NotAllowed() {

        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.transfer("12345", "67890", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
        assertEquals(500, service.findAccount("67890").getBalance());
    }
    @Test
    void Unverified_Receive_NotAllowed() {

        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");
        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.TARGET_NOT_ALLOWED, service.transfer("67890", "12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
        assertEquals(500, service.findAccount("67890").getBalance());
    }
    @Test
    void Suspended_Deposit_NotAllowed() {

        service.verify("12345");
        service.reportViolation("12345");
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.deposit("12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
    }
    @Test
    void Suspended_Withdraw_NotAllowed() {

        service.verify("12345");
        service.reportViolation("12345");
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.withdraw("12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
    }
    @Test
    void Suspended_Transfer_NotAllowed() {

        service.verify("12345");
        service.reportViolation("12345");
        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.transfer("12345", "67890", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
        assertEquals(500, service.findAccount("67890").getBalance());
    }
    @Test
    void Suspended_Receive_NotAllowed() {

        service.verify("12345");
        service.reportViolation("12345");
        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.TARGET_NOT_ALLOWED, service.transfer("67890", "12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
        assertEquals(500, service.findAccount("67890").getBalance());
    }
    @Test
    void Closed_Deposit_NotAllowed() {

        service.verify("12345");
        service.adminClose("12345");
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.deposit("12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
    }
    @Test
    void Closed_Withdraw_NotAllowed() {

        service.verify("12345");
        service.adminClose("12345");
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.withdraw("12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
    }
    @Test
    void Closed_Transfer_NotAllowed() {

        service.verify("12345");
        service.adminClose("12345");
        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, service.transfer("12345", "67890", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
        assertEquals(500, service.findAccount("67890").getBalance());
    }
    @Test
    void Closed_Receive_NotAllowed() {

        service.verify("12345");
        service.adminClose("12345");
        service.openAccount("67890", "Salah", "456", 500);
        service.verify("67890");

        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
        assertEquals(AccountStatus.VERIFIED, service.findAccount("67890").getStatus());

        assertEquals(TransactionResult.TARGET_NOT_ALLOWED, service.transfer("67890", "12345", 200));
        assertEquals(1000, service.findAccount("12345").getBalance());
        assertEquals(500, service.findAccount("67890").getBalance());
    }
}