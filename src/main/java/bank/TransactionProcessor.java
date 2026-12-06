package bank;

import java.util.List;

/**
 * Validates and dispatches transaction requests, one at a time or in a batch.
 * Target of the white-box section: process() has the decision paths,
 * processBatch() has the loop.
 */
public class TransactionProcessor {

    /** A batch stops after this many failed transactions; the rest are skipped. */
    public static final int MAX_FAILURES_PER_BATCH = 3;

    private final AccountService service;

    public TransactionProcessor(AccountService service) {
        this.service = service;
    }

    /** Processes one transaction and returns its result. */
    public TransactionResult process(Transaction tx) {
        if (tx == null || tx.getType() == null) {                    // D1
            return TransactionResult.INVALID_REQUEST;
        }
        if (tx.getAccountNumber() == null) {                         // D2
            return TransactionResult.INVALID_REQUEST;
        }
        double amount = tx.getAmount();
        if (Double.isNaN(amount) || amount <= 0) {                   // D3
            return TransactionResult.INVALID_AMOUNT;
        }

        switch (tx.getType()) {                                       // D4
            case DEPOSIT:
                return service.deposit(tx.getAccountNumber(), amount);
            case WITHDRAW:
                return service.withdraw(tx.getAccountNumber(), amount);
            case TRANSFER:
                if (tx.getTargetAccount() == null) {                 // D5
                    return TransactionResult.INVALID_REQUEST;
                }
                return service.transfer(tx.getAccountNumber(), tx.getTargetAccount(), amount);
            default:
                return TransactionResult.INVALID_REQUEST;
        }
    }

    /**
     * Processes the transactions in order.
     * Stops early once MAX_FAILURES_PER_BATCH transactions have failed;
     * the remaining ones are counted as skipped.
     */
    public BatchResult processBatch(List<Transaction> transactions) {
        BatchResult summary = new BatchResult();
        if (transactions == null || transactions.isEmpty()) {        // D6
            return summary;
        }

        for (int i = 0; i < transactions.size(); i++) {               // L1
            if (summary.getFailureCount() >= MAX_FAILURES_PER_BATCH) {    // D7
                summary.markAborted(transactions.size() - i);
                break;
            }
            Transaction tx = transactions.get(i);
            TransactionResult result = process(tx);
            if (result == TransactionResult.SUCCESS) {                // D8
                summary.recordSuccess(tx.getAmount());
            } else {
                summary.recordFailure(result);
            }
        }
        return summary;
    }
}
