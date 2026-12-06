package bank;

import java.util.Collections;
import java.util.List;

/**
 * Business rules: account lifecycle (state diagram), state-dependent access,
 * and money movement on top of the instructor's Account class.
 *
 * State rules (see README "Assumptions"):
 *   Verified   : deposit, withdraw, transfer, view
 *   Unverified : view only
 *   Suspended  : view only
 *   Closed     : view only (final state)
 */
public class AccountService {

    /** Maximum amount for ONE transfer. Exactly 5000.00 is allowed; 5000.01 is not. */
    public static final double TRANSFER_LIMIT = 5000.00;

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    // ------------------------------------------------------------------
    // Accounts
    // ------------------------------------------------------------------

    /** Opens a new account in the Unverified state. Returns false if the number is taken or input is invalid. */
    public boolean openAccount(String accountNumber, String ownerName, String password, double initialBalance) {
        if (accountNumber == null || accountNumber.isBlank()) return false;
        if (repository.exists(accountNumber)) return false;
        if (initialBalance < 0) return false;
        repository.save(new ClientAccount(accountNumber, ownerName, password,
                initialBalance, AccountStatus.UNVERIFIED));
        return true;
    }

    /** Returns the account, or null if it does not exist. */
    public ClientAccount findAccount(String accountNumber) {
        return repository.findByNumber(accountNumber);
    }

    /** Returns the account if the number and password match, otherwise null. */
    public ClientAccount authenticate(String accountNumber, String password) {
        ClientAccount account = repository.findByNumber(accountNumber);
        if (account == null) return null;
        if (!account.checkPassword(password)) return null;
        return account;
    }

    public List<StatementEntry> getStatement(String accountNumber) {
        ClientAccount account = repository.findByNumber(accountNumber);
        if (account == null) return Collections.emptyList();
        return account.getStatement();
    }

    // ------------------------------------------------------------------
    // State transitions (state diagram). Each returns true if the
    // transition happened, false if it is illegal or the account is missing.
    // ------------------------------------------------------------------

    /** event(Verify): Unverified -> Verified. */
    public boolean verify(String accountNumber) {
        return transition(accountNumber, AccountStatus.UNVERIFIED, AccountStatus.VERIFIED);
    }

    /** event(Violation): Verified -> Suspended. */
    public boolean reportViolation(String accountNumber) {
        return transition(accountNumber, AccountStatus.VERIFIED, AccountStatus.SUSPENDED);
    }

    /** event(Appeal): Suspended -> Verified. */
    public boolean appeal(String accountNumber) {
        return transition(accountNumber, AccountStatus.SUSPENDED, AccountStatus.VERIFIED);
    }

    /** AdminAction: Verified or Suspended -> Closed.*/
    public boolean adminClose(String accountNumber) {
        ClientAccount account = repository.findByNumber(accountNumber);
        if (account == null) return false;
        String status = account.getStatus();
        if (!AccountStatus.VERIFIED.equals(status) && !AccountStatus.SUSPENDED.equals(status)) return false;
        account.setStatus(AccountStatus.CLOSED);
        repository.save(account);
        return true;
    }

    private boolean transition(String accountNumber, String requiredFrom, String to) {
        ClientAccount account = repository.findByNumber(accountNumber);
        if (account == null) return false;
        if (!requiredFrom.equals(account.getStatus())) return false;
        account.setStatus(to);
        repository.save(account);
        return true;
    }

    // ------------------------------------------------------------------
    // State-dependent access
    // ------------------------------------------------------------------

    /** Only Verified accounts may deposit, withdraw or transfer. */
    public boolean canTransact(String status) {
        return AccountStatus.VERIFIED.equals(status);
    }

    // ------------------------------------------------------------------
    // Money movement
    // ------------------------------------------------------------------

    public TransactionResult deposit(String accountNumber, double amount) {
        ClientAccount account = repository.findByNumber(accountNumber);
        if (account == null) return TransactionResult.ACCOUNT_NOT_FOUND;
        if (!canTransact(account.getStatus())) return TransactionResult.ACCOUNT_NOT_ALLOWED;
        if (!account.getAccount().deposit(amount)) return TransactionResult.INVALID_AMOUNT;
        account.addStatementEntry(new StatementEntry("DEPOSIT", amount, account.getBalance(), "Cash deposit"));
        repository.save(account);
        return TransactionResult.SUCCESS;
    }

    public TransactionResult withdraw(String accountNumber, double amount) {
        ClientAccount account = repository.findByNumber(accountNumber);
        if (account == null) return TransactionResult.ACCOUNT_NOT_FOUND;
        if (!canTransact(account.getStatus())) return TransactionResult.ACCOUNT_NOT_ALLOWED;
        if (amount <= 0) return TransactionResult.INVALID_AMOUNT;
        if (!account.getAccount().withdraw(amount)) return TransactionResult.INSUFFICIENT_FUNDS;
        account.addStatementEntry(new StatementEntry("WITHDRAW", amount, account.getBalance(), "Cash withdrawal"));
        repository.save(account);
        return TransactionResult.SUCCESS;
    }

    /**
     * Moves money from one account to another.
     * Rules: amount &gt; 0, amount &lt;= TRANSFER_LIMIT, different accounts,
     * both exist, both Verified, enough balance in the source.
     */
    public TransactionResult transfer(String fromNumber, String toNumber, double amount) {
        if (amount <= 0) return TransactionResult.INVALID_AMOUNT;
        if (amount > TRANSFER_LIMIT) return TransactionResult.LIMIT_EXCEEDED;
        if (fromNumber != null && fromNumber.equals(toNumber)) return TransactionResult.SAME_ACCOUNT;

        ClientAccount from = repository.findByNumber(fromNumber);
        if (from == null) return TransactionResult.ACCOUNT_NOT_FOUND;
        ClientAccount to = repository.findByNumber(toNumber);
        if (to == null) return TransactionResult.TARGET_NOT_FOUND;

        if (!canTransact(from.getStatus())) return TransactionResult.ACCOUNT_NOT_ALLOWED;
        if (!canTransact(to.getStatus())) return TransactionResult.TARGET_NOT_ALLOWED;

        if (!from.getAccount().withdraw(amount)) return TransactionResult.INSUFFICIENT_FUNDS;
        if (!to.getAccount().deposit(amount)) {
            from.getAccount().deposit(amount); // roll back the withdrawal
            return TransactionResult.TARGET_NOT_ALLOWED;
        }

        from.addStatementEntry(new StatementEntry("TRANSFER_OUT", amount, from.getBalance(), "Transfer to " + toNumber));
        to.addStatementEntry(new StatementEntry("TRANSFER_IN", amount, to.getBalance(), "Transfer from " + fromNumber));
        repository.save(from);
        repository.save(to);
        return TransactionResult.SUCCESS;
    }
}
