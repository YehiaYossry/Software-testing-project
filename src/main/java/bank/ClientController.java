package bank;

import java.util.List;

/**
 * Sits between the GUI and the service layer: GUI -> ClientController -> TransactionProcessor
 * -> AccountService -> Account. It takes the raw text the user typed, validates it,
 * calls the processor, and returns the message shown in the notification box.
 */
public class ClientController {

    // Messages shown in the GUI notification box
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String LOGIN_FAILED = "Invalid account number or password";
    public static final String DEPOSIT_SUCCESS = "Deposit successful";
    public static final String WITHDRAW_SUCCESS = "Withdrawal successful";
    public static final String TRANSFER_SUCCESS = "Transfer successful";
    public static final String AMOUNT_REQUIRED = "Amount is required";
    public static final String AMOUNT_NOT_NUMBER = "Amount must be a number";
    public static final String AMOUNT_NOT_POSITIVE = "Amount must be greater than zero";
    public static final String AMOUNT_TOO_PRECISE = "Amount can have at most 2 decimal places";
    public static final String TARGET_REQUIRED = "Target account is required";
    public static final String ACCOUNT_NOT_FOUND = "Account not found";
    public static final String TARGET_NOT_FOUND = "Target account not found";
    public static final String NOT_ALLOWED = "Operation not allowed for this account status";
    public static final String TARGET_NOT_ALLOWED = "Target account cannot receive transfers";
    public static final String INSUFFICIENT_FUNDS = "Insufficient funds";
    public static final String LIMIT_EXCEEDED = "Transfer limit exceeded (max 5000.00)";
    public static final String SAME_ACCOUNT = "Cannot transfer to the same account";
    public static final String INVALID_REQUEST = "Invalid request";

    private final AccountService service;
    private final TransactionProcessor processor;

    public ClientController(AccountService service, TransactionProcessor processor) {
        this.service = service;
        this.processor = processor;
    }

    public String login(String accountNumber, String password) {
        if (isBlank(accountNumber) || isBlank(password)) return LOGIN_FAILED;
        ClientAccount account = service.authenticate(accountNumber.trim(), password);
        return account == null ? LOGIN_FAILED : LOGIN_SUCCESS;
    }

    public String deposit(String accountNumber, String amountText) {
        String error = validateAmount(amountText);
        if (error != null) return error;
        TransactionResult result = processor.process(
                Transaction.deposit(accountNumber, Double.parseDouble(amountText.trim())));
        return toMessage(result, DEPOSIT_SUCCESS);
    }

    public String withdraw(String accountNumber, String amountText) {
        String error = validateAmount(amountText);
        if (error != null) return error;
        TransactionResult result = processor.process(
                Transaction.withdraw(accountNumber, Double.parseDouble(amountText.trim())));
        return toMessage(result, WITHDRAW_SUCCESS);
    }

    public String transfer(String fromAccount, String targetText, String amountText) {
        if (isBlank(targetText)) return TARGET_REQUIRED;
        String error = validateAmount(amountText);
        if (error != null) return error;
        TransactionResult result = processor.process(
                Transaction.transfer(fromAccount, targetText.trim(), Double.parseDouble(amountText.trim())));
        return toMessage(result, TRANSFER_SUCCESS);
    }

    /** Data for the dashboard, or null if the account does not exist. */
    public DashboardView getDashboard(String accountNumber) {
        ClientAccount account = service.findAccount(accountNumber);
        if (account == null) return null;
        boolean active = service.canTransact(account.getStatus());
        return new DashboardView(account.getOwnerName(), account.getAccountNumber(),
                account.getBalance(), account.getStatus(),
                active, active, active, true);   // View Statement is always available
    }

    public List<StatementEntry> viewStatement(String accountNumber) {
        return service.getStatement(accountNumber);
    }

    /**
     * Checks the text typed in the Amount field.
     * Returns null if it is valid, otherwise the error message to show.
     */
    String validateAmount(String amountText) {
        if (isBlank(amountText)) return AMOUNT_REQUIRED;
        String text = amountText.trim();
        // Plain decimal numbers only: "100", "100.5", ".5", "-20". Rejects "abc", "1e3", "10d", "NaN".
        if (!text.matches("[+-]?(\\d+\\.?\\d*|\\.\\d+)")) return AMOUNT_NOT_NUMBER;
        double value = Double.parseDouble(text);
        if (value <= 0) return AMOUNT_NOT_POSITIVE;
        int dot = text.indexOf('.');
        if (dot >= 0 && text.length() - dot - 1 > 2) return AMOUNT_TOO_PRECISE;
        return null;
    }

    private String toMessage(TransactionResult result, String successMessage) {
        switch (result) {
            case SUCCESS:             return successMessage;
            case INVALID_AMOUNT:      return AMOUNT_NOT_POSITIVE;
            case ACCOUNT_NOT_FOUND:   return ACCOUNT_NOT_FOUND;
            case TARGET_NOT_FOUND:    return TARGET_NOT_FOUND;
            case ACCOUNT_NOT_ALLOWED: return NOT_ALLOWED;
            case TARGET_NOT_ALLOWED:  return TARGET_NOT_ALLOWED;
            case INSUFFICIENT_FUNDS:  return INSUFFICIENT_FUNDS;
            case LIMIT_EXCEEDED:      return LIMIT_EXCEEDED;
            case SAME_ACCOUNT:        return SAME_ACCOUNT;
            default:                  return INVALID_REQUEST;
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
