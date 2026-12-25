package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntegrationTest {

    @Mock
    private AccountRepository repo;

    private ClientController controller;

    @BeforeEach
    void setUp() {
        AccountService service = new AccountService(repo);
        TransactionProcessor processor = new TransactionProcessor(service);
        controller = new ClientController(service, processor);
    }

    private ClientAccount givenAccount(String number, double balance, String status) {
        ClientAccount account = new ClientAccount(number, "Test User", "pass" + number, balance, status);
        when(repo.findByNumber(number)).thenReturn(account);
        return account;
    }

    // DEPOSIT
    @Test
    void IT01_validDeposit() {

        ClientAccount account = givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        String message = controller.deposit("1001", "100");
        assertEquals(ClientController.DEPOSIT_SUCCESS, message);
        assertEquals(1100.00, account.getBalance(), 0.001);
        verify(repo, times(1)).save(account);
    }

    @Test
    void IT02_invalidAmounts() {

        assertEquals(ClientController.AMOUNT_REQUIRED, controller.deposit("1001", ""));
        assertEquals(ClientController.AMOUNT_NOT_NUMBER, controller.deposit("1001", "joe"));
        assertEquals(ClientController.AMOUNT_NOT_POSITIVE, controller.deposit("1001", "-300"));
        assertEquals(ClientController.AMOUNT_NOT_POSITIVE, controller.deposit("1001", "0"));
        assertEquals(ClientController.AMOUNT_TOO_PRECISE, controller.deposit("1001", "50.666"));
        verifyNoInteractions(repo);
    }

    @Test
    void IT03_depositSuspended() {
        ClientAccount account = givenAccount("1002", 500.00, AccountStatus.SUSPENDED);
        String message = controller.deposit("1002", "100");
        assertEquals(ClientController.NOT_ALLOWED, message);
        assertEquals(500.00, account.getBalance(), 0.001);
        verify(repo, never()).save(any());
    }

    @Test
    void IT04_accountNotFound() {
        String message = controller.deposit("9999", "100");
        assertEquals(ClientController.ACCOUNT_NOT_FOUND, message);
        verify(repo).findByNumber("9999");
        verify(repo, never()).save(any());
    }

    // WITHDRAW
    @Test
    void IT05_validWithdraw() {
        ClientAccount account = givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        String message = controller.withdraw("1001", "200");
        assertEquals(ClientController.WITHDRAW_SUCCESS, message);
        assertEquals(800.00, account.getBalance(), 0.001);
        verify(repo, times(1)).save(account);
    }

    @Test
    void IT06_withdrawInsufficientFunds() {
        ClientAccount account = givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        String message = controller.withdraw("1001", "1500");
        assertEquals(ClientController.INSUFFICIENT_FUNDS, message);
        assertEquals(1000.00, account.getBalance(), 0.001);
        verify(repo, never()).save(any());
    }

    // TRANSFER
    @Test
    void IT07_validTransfer() {
        ClientAccount from = givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        ClientAccount to   = givenAccount("1005", 7000.00, AccountStatus.VERIFIED);
        String message = controller.transfer("1001", "1005", "300");
        assertEquals(ClientController.TRANSFER_SUCCESS, message);
        assertEquals(700.00,  from.getBalance(), 0.001);
        assertEquals(7300.00, to.getBalance(),   0.001);
        verify(repo).save(from);
        verify(repo).save(to);
    }

    @Test
    void IT08_targetRequired() {
        String message = controller.transfer("1001", "", "100");
        assertEquals(ClientController.TARGET_REQUIRED, message);
        verifyNoInteractions(repo);
    }

    @Test
    void IT09_limitExceeded() {
        String message = controller.transfer("1005", "1001", "5000.01");
        assertEquals(ClientController.LIMIT_EXCEEDED, message);
        verifyNoInteractions(repo);
    }

    @Test
    void IT10_sameAccount() {
        String message = controller.transfer("1001", "1001", "100");
        assertEquals(ClientController.SAME_ACCOUNT, message);
        verifyNoInteractions(repo);
    }

    @Test
    void IT11_targetNotFound() {
        ClientAccount from = givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        String message = controller.transfer("1001", "9999", "100");
        assertEquals(ClientController.TARGET_NOT_FOUND, message);
        assertEquals(1000.00, from.getBalance(), 0.001);
        verify(repo, never()).save(any());
    }

    @Test
    void IT12_targetSuspended() {
        ClientAccount from = givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        ClientAccount to   = givenAccount("1002", 500.00,  AccountStatus.SUSPENDED);
        String message = controller.transfer("1001", "1002", "100");
        assertEquals(ClientController.TARGET_NOT_ALLOWED, message);
        assertEquals(1000.00, from.getBalance(), 0.001);
        assertEquals(500.00,  to.getBalance(),   0.001);
        verify(repo, never()).save(any());
    }

    // DASHBOARD
    @Test
    void IT13_dashboardVerified() {
        givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        DashboardView view = controller.getDashboard("1001");
        assertEquals("Test User", view.getClientName());
        assertEquals("1001", view.getAccountNumber());
        assertEquals(1000.00, view.getBalance(), 0.001);
        assertEquals(AccountStatus.VERIFIED, view.getStatus());
        assertTrue(view.isDepositEnabled());
        assertTrue(view.isWithdrawEnabled());
        assertTrue(view.isTransferEnabled());
        assertTrue(view.isStatementEnabled());
        verify(repo, never()).save(any());
    }

    @Test
    void IT14_dashboardSuspended() {
        givenAccount("1002", 500.00, AccountStatus.SUSPENDED);
        DashboardView view = controller.getDashboard("1002");
        assertEquals(AccountStatus.SUSPENDED, view.getStatus());
        assertFalse(view.isDepositEnabled());
        assertFalse(view.isWithdrawEnabled());
        assertFalse(view.isTransferEnabled());
        assertTrue(view.isStatementEnabled());
        verify(repo, never()).save(any());
    }

    // LOGIN
    @Test
    void IT15_loginSuccess() {
        givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        String message = controller.login("1001", "pass1001");
        assertEquals(ClientController.LOGIN_SUCCESS, message);
        verify(repo, never()).save(any());
    }

    @Test
    void IT16_loginWrongPassword() {
        givenAccount("1001", 1000.00, AccountStatus.VERIFIED);
        String message = controller.login("1001", "wrong");
        assertEquals(ClientController.LOGIN_FAILED, message);
        verify(repo, never()).save(any());
    }
}