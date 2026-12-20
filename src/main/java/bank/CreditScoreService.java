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

        if (score < 300 || score > 850) {
            throw new IllegalArgumentException(INVALID_SCORE);
        }
        if (score <= 579) {
            return CreditRating.POOR;
        }
        if (score <= 669) {
            return CreditRating.FAIR;
        }
        if (score <= 739) {
            return CreditRating.GOOD;
        }
        if (score <= 799) {
            return CreditRating.VERY_GOOD;
        }
        return CreditRating.EXCELLENT;
    }


    public double maxLoanFor(CreditRating rating) {
        switch (rating) {
            case POOR, FAIR -> {
                return 0;
            }
            case GOOD -> {
                return 10000;
            }
            case VERY_GOOD -> {
                return 25000;
            }
            case EXCELLENT -> {
                return 50000;
            }
        }
        throw new IllegalArgumentException(INVALID_SCORE);

    }


    public CreditCheckResult checkCredit(String accountNumber) {
        // R1a: no account number given
        if (accountNumber == null || accountNumber.isBlank()) {
            return new CreditCheckResult(false, 0, null, false, 0, ACCOUNT_NOT_FOUND);
        }

        // R1b: number given, but no such account in the bank
        ClientAccount account = accountService.findAccount(accountNumber);
        if (account == null) {
            return new CreditCheckResult(false, 0, null, false, 0, ACCOUNT_NOT_FOUND);
        }
        // R2: only Verified accounts may be checked
        if (!account.getStatus().equals(AccountStatus.VERIFIED)) {
            return new CreditCheckResult(false, 0, null, false, 0, NOT_ALLOWED);
        }
        // Ask the credit bureau for the score (only once)
        int score = creditBureau.getScore(accountNumber);

        // R3: score must be in the valid range 300–850
        if (score < 300 || score > 850) {
            return new CreditCheckResult(false, 0, null, false, 0, INVALID_SCORE);
        }

        // R4–R6: everything is valid → build the successful result
        CreditRating rating = rate(score);
        double maxLoan = maxLoanFor(rating);
        boolean eligible = maxLoan > 0;
        return new CreditCheckResult(true, score, rating, eligible, maxLoan, CHECK_COMPLETED);

    }
}
