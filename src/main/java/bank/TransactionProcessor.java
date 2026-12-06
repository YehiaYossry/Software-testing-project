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
    public TransactionResult process(Transaction tx) { //1
        if (tx == null || tx.getType() == null) {       //2
            return TransactionResult.INVALID_REQUEST; //3
        } //4
        if (tx.getAccountNumber() == null) {           //5
            return TransactionResult.INVALID_REQUEST; //6
        } //7
        double amount = tx.getAmount(); //8
        if (Double.isNaN(amount) || amount <= 0) {        //9
            return TransactionResult.INVALID_AMOUNT; //10
        } //11

        switch (tx.getType()) {    //12
            case DEPOSIT:
                return service.deposit(tx.getAccountNumber(), amount); //13
            case WITHDRAW:
                return service.withdraw(tx.getAccountNumber(), amount); //14
            case TRANSFER:
                if (tx.getTargetAccount() == null) {          //15        // D5
                    return TransactionResult.INVALID_REQUEST; //16
                } //17
                return service.transfer(tx.getAccountNumber(), tx.getTargetAccount(), amount); //18
            default:
                return TransactionResult.INVALID_REQUEST; //19
        }
    }//20

    /**
     * Processes the transactions in order.
     * Stops early once MAX_FAILURES_PER_BATCH transactions have failed;
     * the remaining ones are counted as skipped.
     */
    public BatchResult processBatch(List<Transaction> transactions) {//1
        BatchResult summary = new BatchResult();//2
        if (transactions == null || transactions.isEmpty()) {//3
            return summary;//4
        }//5

        for (int i = 0; i < transactions.size(); i++) {  //6             // L1
            if (summary.getFailureCount() >= MAX_FAILURES_PER_BATCH) {  //7
                summary.markAborted(transactions.size() - i);//8
                break; //9
            }//10
            Transaction tx = transactions.get(i); //11
            TransactionResult result = process(tx); //12
            if (result == TransactionResult.SUCCESS) {  //13              // D8
                summary.recordSuccess(tx.getAmount()); //14
            }//15
            else {//16
                summary.recordFailure(result);//17
            }//18
        }//19
        return summary;//20
    }//21
}
