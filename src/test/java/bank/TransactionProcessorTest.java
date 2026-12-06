package bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("TransactionProcessor - white-box tests (CFG paths)")
class TransactionProcessorTest {

    private static final double DELTA = 0.001;

    private AccountService service;
    private TransactionProcessor processor;

    @BeforeEach
    void setUp() {
        // Fresh copy of the demo data before every test, so tests do not share balances.
        service = new AccountService(SampleData.createRepository());
        processor = new TransactionProcessor(service);
    }

    private double balanceOf(String accountNumber) {
        return service.findAccount(accountNumber).getBalance();
    }

    @Nested
    @DisplayName("CFG 1: process()")
    class ProcessTests {

        @Test
        @DisplayName("WB01 [P1] null transaction -> INVALID_REQUEST")
        void wb01_P1_nullTransaction() {
            // Path P1: 1-2-3-20   (node 2 = T because tx == null)
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(null));
        }

        @Test
        @DisplayName("WB02 [P1] null type -> INVALID_REQUEST")
        void wb02_P1_nullType() {
            // Path P1: 1-2-3-20   (node 2 = T because tx.getType() == null)
            Transaction tx = new Transaction(null, "1001", null, 100);
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB03 [P2] null account number -> INVALID_REQUEST")
        void wb03_P2_nullAccountNumber() {
            // Path P2: 1-2-4-5-6-20   (node 2 = F, node 5 = T)
            Transaction tx = Transaction.deposit(null, 100);
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(tx));
        }

        @Test
        @DisplayName("WB04 [P3] amount NaN -> INVALID_AMOUNT")
        void wb04_P3_amountNaN() {
            // Path P3: 1-2-4-5-7-8-9-10-20   (node 9 = T because amount is NaN)
            Transaction tx = Transaction.deposit("1001", Double.NaN);
            assertEquals(TransactionResult.INVALID_AMOUNT, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB05 [P3] amount 0 (boundary) -> INVALID_AMOUNT")
        void wb05_P3_amountZero() {
            // Path P3: 1-2-4-5-7-8-9-10-20   (node 9 = T because amount == 0, boundary value)
            Transaction tx = Transaction.deposit("1001", 0);
            assertEquals(TransactionResult.INVALID_AMOUNT, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB06 [P3] negative amount -> INVALID_AMOUNT")
        void wb06_P3_amountNegative() {
            // Path P3: 1-2-4-5-7-8-9-10-20   (node 9 = T because amount < 0)
            Transaction tx = Transaction.withdraw("1001", -50);
            assertEquals(TransactionResult.INVALID_AMOUNT, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB07 [P4] valid deposit -> SUCCESS")
        void wb07_P4_validDeposit() {
            // Path P4: 1-2-4-5-7-8-9-11-12-13-20   (node 12 = DEPOSIT)
            Transaction tx = Transaction.deposit("1001", 100);
            assertEquals(TransactionResult.SUCCESS, processor.process(tx));
            assertEquals(1100.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB08 [P5] valid withdrawal -> SUCCESS")
        void wb08_P5_validWithdraw() {
            // Path P5: 1-2-4-5-7-8-9-11-12-14-20   (node 12 = WITHDRAW)
            Transaction tx = Transaction.withdraw("1001", 100);
            assertEquals(TransactionResult.SUCCESS, processor.process(tx));
            assertEquals(900.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB09 [P6] transfer with null target -> INVALID_REQUEST")
        void wb09_P6_transferNullTarget() {
            // Path P6: 1-2-4-5-7-8-9-11-12-15-16-20   (node 12 = TRANSFER, node 15 = T)
            Transaction tx = Transaction.transfer("1001", null, 100);
            assertEquals(TransactionResult.INVALID_REQUEST, processor.process(tx));
            assertEquals(1000.00, balanceOf("1001"), DELTA);
        }

        @Test
        @DisplayName("WB10 [P7] valid transfer -> SUCCESS")
        void wb10_P7_validTransfer() {
            // Path P7: 1-2-4-5-7-8-9-11-12-15-17-18-20   (node 12 = TRANSFER, node 15 = F)
            Transaction tx = Transaction.transfer("1001", "1005", 100);
            assertEquals(TransactionResult.SUCCESS, processor.process(tx));
            assertEquals(900.00, balanceOf("1001"), DELTA);
            assertEquals(7100.00, balanceOf("1005"), DELTA);
        }

        @Test
        @DisplayName("WB11 [P5] withdraw from Suspended account -> service result returned")
        void wb11_P5_withdrawSuspended() {
            // Path P5: 1-2-4-5-7-8-9-11-12-14-20   (node 12 = WITHDRAW)
            // Same path as WB08, but node 14 returns the service's failure unchanged.
            Transaction tx = Transaction.withdraw("1002", 50);
            assertEquals(TransactionResult.ACCOUNT_NOT_ALLOWED, processor.process(tx));
            assertEquals(500.00, balanceOf("1002"), DELTA);
        }

        // P8 (node 19, default) is infeasible: no test can be written for it.
    }

    @Nested
    @DisplayName("CFG 2: processBatch()")
    class ProcessBatchTests {

        @Test
        @DisplayName("WB12 [P1] null list -> empty summary")
        void wb12_P1_nullList() {
            // Path P1: 1-2-3-4-21   (node 3 = T because list == null)
            BatchResult r = processor.processBatch(null);
            assertEquals(0, r.getSuccessCount());
            assertEquals(0, r.getFailureCount());
            assertEquals(0, r.getSkippedCount());
            assertFalse(r.isAborted());
            assertTrue(r.getResults().isEmpty());
        }

        @Test
        @DisplayName("WB13 [P1] empty list -> empty summary")
        void wb13_P1_emptyList() {
            // Path P1: 1-2-3-4-21   (node 3 = T because list is empty)
            BatchResult r = processor.processBatch(Collections.emptyList());
            assertEquals(0, r.getSuccessCount());
            assertEquals(0, r.getFailureCount());
            assertFalse(r.isAborted());
        }

        @Test
        @DisplayName("WB14 [P2, P5] two valid transactions -> both succeed")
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
        @DisplayName("WB15 [P2, P3] one valid + one invalid -> 1 success, 1 failure")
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
        @DisplayName("WB16 [P3, P5] exactly 3 failures -> NOT aborted (loop boundary)")
        void wb16_P3_P5_exactlyMaxFailures() {
            // Path P3 repeated 3 times (node 13 = F each time).
            // After the 3rd failure node 6 = F (i == size), so node 7 is never T
            // and the loop ends normally: 6 -> 20 -> 21.
            List<Transaction> batch = invalidBatch(3);
            BatchResult r = processor.processBatch(batch);

            assertEquals(3, r.getFailureCount());
            assertEquals(0, r.getSkippedCount());
            assertFalse(r.isAborted());
        }

        @Test
        @DisplayName("WB17 [P4] 5 failures -> aborted after 3, 2 skipped")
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
        @DisplayName("WB18 [P4] success, then 3 failures -> abort, last valid tx skipped")
        void wb18_P4_successThenAbort() {
            // Node 13 = T once, node 13 = F three times, then node 7 = T -> 8 -> 9 -> 20 -> 21.
            // The last deposit is valid but must be skipped (break at node 9).
            List<Transaction> batch = new ArrayList<>();
            batch.add(Transaction.deposit("1001", 100));   // success
            batch.addAll(invalidBatch(3));                  // 3 failures
            batch.add(Transaction.deposit("1001", 200));   // skipped
            BatchResult r = processor.processBatch(batch);

            assertEquals(1, r.getSuccessCount());
            assertEquals(3, r.getFailureCount());
            assertEquals(1, r.getSkippedCount());
            assertTrue(r.isAborted());
            assertEquals(1100.00, balanceOf("1001"), DELTA);   // 200 was NOT deposited
        }

        @Test
        @DisplayName("WB19 [P3] null element inside batch -> counted as a failure")
        void wb19_P3_nullElementInBatch() {
            // 1st iteration: node 12 calls process(null) -> INVALID_REQUEST, node 13 = F (P3)
            // 2nd iteration: node 13 = T, then node 6 = F -> 20 -> 21
            List<Transaction> batch = new ArrayList<>();
            batch.add(null);
            batch.add(Transaction.deposit("1001", 100));
            BatchResult r = processor.processBatch(batch);

            assertEquals(1, r.getSuccessCount());
            assertEquals(1, r.getFailureCount());
            assertEquals(TransactionResult.INVALID_REQUEST, r.getResults().get(0));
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