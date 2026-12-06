package bank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Summary of TransactionProcessor.processBatch(...). */
public class BatchResult {

    private int successCount;
    private int failureCount;
    private int skippedCount;
    private double totalProcessed;
    private boolean aborted;
    private final List<TransactionResult> results = new ArrayList<>();

    void recordSuccess(double amount) {
        successCount++;
        totalProcessed += amount;
        results.add(TransactionResult.SUCCESS);
    }

    void recordFailure(TransactionResult result) {
        failureCount++;
        results.add(result);
    }

    void markAborted(int skipped) {
        aborted = true;
        skippedCount = skipped;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    /** Transactions never attempted because the batch was aborted. */
    public int getSkippedCount() {
        return skippedCount;
    }

    /** Sum of the amounts of the successful transactions. */
    public double getTotalProcessed() {
        return totalProcessed;
    }

    public boolean isAborted() {
        return aborted;
    }

    /** Result of each attempted transaction, in order. */
    public List<TransactionResult> getResults() {
        return Collections.unmodifiableList(results);
    }
}
