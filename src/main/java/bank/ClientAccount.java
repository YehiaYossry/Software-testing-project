package bank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A client's account as stored in the repository ("database row").
 * It wraps the instructor's Account (which only knows balance and status)
 * and adds what the GUI needs: account number, client name, password,
 * a readable status and the statement history.
 */
public class ClientAccount {

    private final String accountNumber;
    private final String ownerName;
    private final String password;
    private final Account account;
    private String status;
    private final List<StatementEntry> statement = new ArrayList<>();

    public ClientAccount(String accountNumber, String ownerName, String password,
                         double initialBalance, String status) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.password = password;
        this.status = status;
        this.account = new Account(initialBalance, status);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public boolean checkPassword(String candidate) {
        return password != null && password.equals(candidate);
    }

    /** The instructor's Account object that holds the balance. */
    public Account getAccount() {
        return account;
    }

    public double getBalance() {
        return account.getBalance();
    }

    public String getStatus() {
        return status;
    }

    /** Changes the status here AND inside the wrapped Account so both agree. */
    void setStatus(String newStatus) {
        this.status = newStatus;
        account.setStatus(newStatus);
    }

    void addStatementEntry(StatementEntry entry) {
        statement.add(entry);
    }

    public List<StatementEntry> getStatement() {
        return Collections.unmodifiableList(statement);
    }
}
