package bank;

import java.util.List;

/**
 * Stand-in for the database. AccountService only talks to this interface,
 * so tests can pass the in-memory version or a mock/stub of their own.
 */
public interface AccountRepository {

    void save(ClientAccount account);

    /** Returns the account, or null if no account has that number. */
    ClientAccount findByNumber(String accountNumber);

    boolean exists(String accountNumber);

    List<ClientAccount> findAll();
}
