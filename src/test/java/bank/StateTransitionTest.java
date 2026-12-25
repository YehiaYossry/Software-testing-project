package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StateTransitionTest {

    private AccountService service;
    private InMemoryAccountRepository repository;

    @BeforeEach
    void setUp() {

        repository = new InMemoryAccountRepository();
        service = new AccountService(repository);

        service.openAccount("12345", "John", "123", 1000);
    }

    @Test
    void State_Coverage() {

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertTrue(service.verify("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertTrue(service.reportViolation("12345"));
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());

        assertTrue(service.adminClose("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
    }

    @Test
    void Event_Coverage() {

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertTrue(service.verify("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertTrue(service.reportViolation("12345"));
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());

        assertTrue(service.appeal("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertTrue(service.adminClose("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
    }

    @Test
    void Transition_Unverified_To_Verified() {

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());
        assertTrue(service.verify("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
    }

    @Test
    void Transition_Verified_To_Suspended() {

        service.verify("12345");
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
        assertTrue(service.reportViolation("12345"));
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());
    }

    @Test
    void Transition_Suspended_To_Verified() {

        service.verify("12345");
        service.reportViolation("12345");
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());
        assertTrue(service.appeal("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
    }

    @Test
    void Transition_Suspended_To_Closed() {

        service.verify("12345");
        service.reportViolation("12345");
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());
        assertTrue(service.adminClose("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
    }

    @Test
    void Transition_Verified_To_Closed() {

        service.verify("12345");
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
        assertTrue(service.adminClose("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
    }

    @Test
    void Illegal_From_Unverified() {

        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertFalse(service.reportViolation("12345"));
        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertFalse(service.appeal("12345"));
        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());

        assertFalse(service.adminClose("12345"));
        assertEquals(AccountStatus.UNVERIFIED, service.findAccount("12345").getStatus());
    }

    @Test
    void Illegal_From_Verified() {

        service.verify("12345");
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertFalse(service.verify("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());

        assertFalse(service.appeal("12345"));
        assertEquals(AccountStatus.VERIFIED, service.findAccount("12345").getStatus());
    }

    @Test
    void Illegal_From_Suspended() {

        service.verify("12345");
        service.reportViolation("12345");
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());

        assertFalse(service.verify("12345"));
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());

        assertFalse(service.reportViolation("12345"));
        assertEquals(AccountStatus.SUSPENDED, service.findAccount("12345").getStatus());
    }

    @Test
    void Illegal_From_Closed() {

        service.verify("12345");
        service.adminClose("12345");
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());

        assertFalse(service.verify("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());

        assertFalse(service.reportViolation("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());

        assertFalse(service.appeal("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());

        assertFalse(service.adminClose("12345"));
        assertEquals(AccountStatus.CLOSED, service.findAccount("12345").getStatus());
    }
}