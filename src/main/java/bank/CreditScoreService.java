package bank;

public class CreditScoreService {
    public static final String ACCOUNT_NOT_FOUND = "Account not found";
    public static final String NOT_ALLOWED = "Credit check not allowed for this account status";
    public static final String INVALID_SCORE = "Invalid credit score";
    public static final String CHECK_COMPLETED = "Credit check completed";
    private final AccountService accountService;
    private final CreditBureau creditBureau;

    public CreditScoreService(AccountService accountService, CreditBureau creditBureau) {
        this.accountService = accountService;
        this.creditBureau = creditBureau;
    }

    public CreditRating rate(int score) {
        return null;
    }

    public double maxLoanFor(CreditRating rating) {
        return 0.0;
    }

    public CreditCheckResult checkCredit(String accountNumber) {
        return new CreditCheckResult(false, 0, null, false, 0, "");
    }
}
