
package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StateBasedTest {

    private AccountService service;
    private InMemoryAccountRepository repository;

    @BeforeEach
    void setUp() {

        repository = new InMemoryAccountRepository();
        service = new AccountService(repository);

        service.openAccount("12345", "John", "123", 1000);
    }

}
