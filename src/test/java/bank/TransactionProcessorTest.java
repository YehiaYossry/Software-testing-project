package bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TransactionProcessorTest {

    private static final double DELTA = 0.001;

    private AccountService service;
    private TransactionProcessor processor;

    @BeforeEach
    void setUp() {
        service = new AccountService(SampleData.createRepository());
        processor = new TransactionProcessor(service);
    }

    private double balanceOf(String accountNumber) {
        return service.findAccount(accountNumber).getBalance();
    }

    @Nested
    class ProcessTests {

        @Test
        void wb01_P1_nullTransaction() {
            // Path P1: 1-2-3-20
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(null));
        }

        @Test
        void wb02_P1_nullType() {
            // Path P1: 1-2-3-20    //condition testing for the first if condition
            Transaction tx = new Transaction(null, "1001", null, 100);
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb03_P2_nullAccountNumber() {
            // Path P2: 1-2-4-5-6-20
            Transaction tx = Transaction.deposit(null, 100);
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(tx));
        }

        @Test
        void wb04_P3_amountNaN() {
            // Path P3: 1-2-4-5-7-8-9-10-20
            Transaction tx = Transaction.deposit("1001", Double.NaN);
            assertEquals(TransactionResult.INVALID_AMOUNT, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb05_P3_amountZero() {
            // Path P3: 1-2-4-5-7-8-9-10-20 //condition testing for the third if condition
            Transaction tx = Transaction.deposit("1001", 0);
            assertEquals(TransactionResult.INVALID_AMOUNT, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb06_P3_amountNegative() {
            // Path P3: 1-2-4-5-7-8-9-10-20
            Transaction tx = Transaction.withdraw("1001", -50);
            assertEquals(TransactionResult.INVALID_AMOUNT, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb07_P4_validDeposit() {
            // Path P4: 1-2-4-5-7-8-9-11-12-13-20
            Transaction tx = Transaction.deposit("1001", 100);
            assertEquals(TransactionResult.SUCCESS, processor.process(tx));
            assertEquals(1100.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb08_P5_validWithdraw() {
            // Path P5: 1-2-4-5-7-8-9-11-12-14-20
            Transaction tx = Transaction.withdraw("1001", 100);
            assertEquals(TransactionResult.SUCCESS, processor.process(tx));
            assertEquals(900.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb11_P5_withdrawSuspended() {
            // Path P5: 1-2-4-5-7-8-9-11-12-14-20
            Transaction tx = Transaction.withdraw("1002", 50);
            assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, processor.process(tx));
            assertEquals(500.00, balanceOf("1002"), DELTA);
        }

        @Test
        void wb09_P6_transferNullTarget() {
            // Path P6: 1-2-4-5-7-8-9-11-12-15-16-20
            Transaction tx = Transaction.transfer("1001", null, 100);
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb10_P7_validTransfer() {
            // Path P7: 1-2-4-5-7-8-9-11-12-15-17-18-20
            Transaction tx = Transaction.transfer("1001", "1005", 100);
            assertEquals(TransactionResult.SUCCESS, processor.process(tx));
            assertEquals(900.00, balanceOf("1001"), DELTA);
            assertEquals(7100.00, balanceOf("1005"), DELTA);
        }

        // P8 (node 19, default) is infeasible: no test can be written for it.
    }

    @Nested
    class ProcessBatchTests {

        @Test
        void wb12_P1_nullList() {
            // Path P1: 1-2-3-4-21
            BatchResult r = processor.processBatch(null);
            assertEquals(0, r.getSuccessCount());
            assertEquals(0, r.getFailureCount());
            assertFalse(r.isAborted());
        }

        @Test
        void wb13_P1_emptyList() {
            // Path P1: 1-2-3-4-21   //condition testing for the first if condition
            BatchResult r = processor.processBatch(Collections.emptyList());
            assertEquals(0, r.getSuccessCount());
            assertEquals(0, r.getFailureCount());
            assertFalse(r.isAborted());
        }

        @Test
        void wb14_P2_P5_allValid() {
            // Path P2: 1-2-3-5-6-7-10-11-12-13-14-15-19-6-20-21   (node 13 = T)
            // Path P5: back edge 19 -> 6 taken twice (2 iterations), then node 6 = F
            List<Transaction> batch = List.of(
                    Transaction.deposit("1001", 100),
                    Transaction.withdraw("1001", 50));
            BatchResult r = processor.processBatch(batch);

            assertEquals(2, r.getSuccessCount());
            assertEquals(0, r.getFailureCount());
            assertEquals(150.00, r.getTotalProcessed(), DELTA);
            assertFalse(r.isAborted());
            assertEquals(1050.00, balanceOf("1001"), DELTA);
        }

        @Test
        void wb15_P2_P3_mixed() {
            // 1st iteration: node 13 = T (P2 branch 14-15)
            // 2nd iteration: node 13 = F (P3 branch 16-17-18), then node 6 = F -> 20 -> 21
            List<Transaction> batch = List.of(
                    Transaction.deposit("1001", 100),
                    Transaction.deposit("1001", 0));
            BatchResult r = processor.processBatch(batch);

            assertEquals(1, r.getSuccessCount());
            assertEquals(1, r.getFailureCount());
            assertEquals(100.00, r.getTotalProcessed(), DELTA);
            assertEquals(List.of(TransactionResult.SUCCESS, TransactionResult.INVALID_AMOUNT),
                    r.getResults());
            assertFalse(r.isAborted());
        }


        @Test
        void wb17_P4_abortAfterMaxFailures() {
            // Path P4: 3 failing iterations, then node 7 = T -> 8 -> 9 (break) -> 20 -> 21
            List<Transaction> batch = invalidBatch(5);
            BatchResult r = processor.processBatch(batch);

            assertEquals(TransactionProcessor.MAX_FAILURES_PER_BATCH, r.getFailureCount());
            assertEquals(2, r.getSkippedCount());
            assertTrue(r.isAborted());
            assertEquals(3, r.getResults().size());
        }


        @Test
        void wb19_P3_nullElementInBatch() {
            // 1st iteration: node 12 calls process(null) -> INVALID_REQUEST, node 13 = F (P3)
            // 2nd iteration: node 13 = T, then node 6 = F -> 20 -> 21
            List<Transaction> batch = new ArrayList<>();
            batch.add(null);
            batch.add(Transaction.deposit("1001", 100));
            BatchResult r = processor.processBatch(batch);

            assertEquals(1, r.getSuccessCount());
            assertEquals(1, r.getFailureCount());
            assertEquals(List.of(TransactionResult.INVALID_REQUEST, TransactionResult.SUCCESS), r.getResults());
        }

        private List<Transaction> invalidBatch(int count) {
            List<Transaction> list = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                list.add(Transaction.deposit("1001", 0));   // always INVALID_AMOUNT
            }
            return list;
        }
    }
}