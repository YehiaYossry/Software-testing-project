package bank;

public class CreditCheckResult {
    private final boolean success;
    private final int score;
    private final CreditRating rating;
    private final boolean loanEligible;
    private final double maxLoanAmount;
    private final String message;

    public CreditCheckResult(boolean success, int score, CreditRating rating, boolean loanEligible, double maxLoanAmount, String message) {
        this.success = success;
        this.score = score;
        this.rating = rating;
        this.loanEligible = loanEligible;
        this.maxLoanAmount = maxLoanAmount;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public int getScore() {
        return score;
    }

    public CreditRating getRating() {
        return rating;
    }

    public boolean isLoanEligible() {
        return loanEligible;
    }

    public double getMaxLoanAmount() {
        return maxLoanAmount;
    }

    public String getMessage() {
        return message;
    }
}
