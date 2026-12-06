package bank;

/** One line of an account statement ("View Statement"). */
public class StatementEntry {

    private final String type;          // DEPOSIT, WITHDRAW, TRANSFER_IN, TRANSFER_OUT
    private final double amount;
    private final double balanceAfter;
    private final String description;

    public StatementEntry(String type, double amount, double balanceAfter, String description) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return type + " " + amount + " -> balance " + balanceAfter + " (" + description + ")";
    }
}
