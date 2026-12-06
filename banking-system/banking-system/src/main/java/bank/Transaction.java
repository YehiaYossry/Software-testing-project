package bank;

/** A transaction request. targetAccount is only used for TRANSFER (null otherwise). */
public class Transaction {

    private final TransactionType type;
    private final String accountNumber;
    private final String targetAccount;
    private final double amount;

    public Transaction(TransactionType type, String accountNumber, String targetAccount, double amount) {
        this.type = type;
        this.accountNumber = accountNumber;
        this.targetAccount = targetAccount;
        this.amount = amount;
    }

    public static Transaction deposit(String accountNumber, double amount) {
        return new Transaction(TransactionType.DEPOSIT, accountNumber, null, amount);
    }

    public static Transaction withdraw(String accountNumber, double amount) {
        return new Transaction(TransactionType.WITHDRAW, accountNumber, null, amount);
    }

    public static Transaction transfer(String from, String to, double amount) {
        return new Transaction(TransactionType.TRANSFER, from, to, amount);
    }

    public TransactionType getType() {
        return type;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getTargetAccount() {
        return targetAccount;
    }

    public double getAmount() {
        return amount;
    }
}
