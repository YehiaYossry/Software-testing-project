package bank;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Simple in-memory "database" (a map keyed by account number). */
public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, ClientAccount> accounts = new LinkedHashMap<>();

    @Override
    public void save(ClientAccount account) {
        accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public ClientAccount findByNumber(String accountNumber) {
        return accounts.get(accountNumber);
    }

    @Override
    public boolean exists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    @Override
    public List<ClientAccount> findAll() {
        return new ArrayList<>(accounts.values());
    }
}
