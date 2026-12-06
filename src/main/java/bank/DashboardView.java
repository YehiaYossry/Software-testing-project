package bank;

/** What the client dashboard shows: fields, status label and which buttons are enabled. */
public class DashboardView {

    private final String clientName;
    private final String accountNumber;
    private final double balance;
    private final String status;
    private final boolean depositEnabled;
    private final boolean withdrawEnabled;
    private final boolean transferEnabled;
    private final boolean statementEnabled;

    public DashboardView(String clientName, String accountNumber, double balance, String status,
                         boolean depositEnabled, boolean withdrawEnabled,
                         boolean transferEnabled, boolean statementEnabled) {
        this.clientName = clientName;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.status = status;
        this.depositEnabled = depositEnabled;
        this.withdrawEnabled = withdrawEnabled;
        this.transferEnabled = transferEnabled;
        this.statementEnabled = statementEnabled;
    }

    public String getClientName() {
        return clientName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getStatus() {
        return status;
    }

    public boolean isDepositEnabled() {
        return depositEnabled;
    }

    public boolean isWithdrawEnabled() {
        return withdrawEnabled;
    }

    public boolean isTransferEnabled() {
        return transferEnabled;
    }

    public boolean isStatementEnabled() {
        return statementEnabled;
    }
}
