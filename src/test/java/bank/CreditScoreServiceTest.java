package bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class CreditScoreServiceTest {
    private static class FakeCreditBureau implements CreditBureau {
        int scoreToReturn;
        int calls = 0;
        String lastAccountNumber;

        @Override
        public int getScore(String accountNumber) {
            calls++;
            lastAccountNumber = accountNumber;
            return scoreToReturn;
        }
    }

    private static final String ACC = "1001";
    private AccountService accountService;
    private FakeCreditBureau bureau;
    private CreditScoreService creditService;

    @BeforeEach
    void setUp() {
         accountService = new AccountService(new InMemoryAccountRepository());
        accountService.openAccount(ACC, "Ahmed Hassan", "pass1001", 1000.00); // starts Unverified
         bureau = new FakeCreditBureau();
        creditService = new CreditScoreService(accountService, bureau);
    }

    private void makeVerified() {
        assertTrue(accountService.verify(ACC), "precondition: account should become Verified");
    }


    //                  -----Testing credit score------------
    @Test
    @DisplayName("TC01 rate(299) throws IllegalArgumentException")
    void tc01_rateBelowRange() {
        assertThrows(IllegalArgumentException.class, () -> creditService.rate(299));
    }


    @Test
    @DisplayName("TC02 rate(300) Poor credit")
    void tc02_rate300() {
        assertEquals(CreditRating.POOR, creditService.rate(300));
    }

    @Test
    @DisplayName("TC03 rate(579) is POOR (top of POOR)")
    void tc03_rate579() {
        assertEquals(CreditRating.POOR, creditService.rate(579));
    }

    @Test
    @DisplayName("TC04 rate(580) is FAIR (bottom of FAIR)")
    void tc04_rate580() {
        assertEquals(CreditRating.FAIR, creditService.rate(580));
    }

    @Test
    @DisplayName("TC05 rate(669) is FAIR (top of FAIR)")
    void tc05_rate669() {
        assertEquals(CreditRating.FAIR, creditService.rate(669));
    }

    @Test
    @DisplayName("TC06 rate(670) is GOOD (bottom of GOOD)")
    void tc06_rate670() {
        assertEquals(CreditRating.GOOD, creditService.rate(670));
    }

    @Test
    @DisplayName("TC07 rate(739) is GOOD (top of GOOD)")
    void tc07_rate739() {
        assertEquals(CreditRating.GOOD, creditService.rate(739));
    }

    @Test
    @DisplayName("TC08 rate(740) is VERY_GOOD (bottom of VERY_GOOD)")
    void tc08_rate740() {
        assertEquals(CreditRating.VERY_GOOD, creditService.rate(740));
    }

    @Test
    @DisplayName("TC09 rate(799) is VERY_GOOD (top of VERY_GOOD)")
    void tc09_rate799() {
        assertEquals(CreditRating.VERY_GOOD, creditService.rate(799));
    }

    @Test
    @DisplayName("TC10 rate(800) is EXCELLENT (bottom of EXCELLENT)")
    void tc10_rate800() {
        assertEquals(CreditRating.EXCELLENT, creditService.rate(800));
    }

    @Test
    @DisplayName("TC11 rate(850) is EXCELLENT (highest valid score)")
    void tc11_rate850() {
        assertEquals(CreditRating.EXCELLENT, creditService.rate(850));
    }

    @Test
    @DisplayName("TC12 rate(851) above range throws IllegalArgumentException")
    void tc12_rateAboveRange() {
        assertThrows(IllegalArgumentException.class, () -> creditService.rate(851));
    }

    //------------Testing Max loan ----------
    @Test
    @DisplayName("TC13 maxLoanFor(POOR) is 0")
    void tc13_maxLoanPoor() {
        assertEquals(0.0, creditService.maxLoanFor(CreditRating.POOR), 0.001);
    }

    @Test
    @DisplayName("TC14 maxLoanFor(FAIR) is 0")
    void tc14_maxLoanFair() {
        assertEquals(0.0, creditService.maxLoanFor(CreditRating.FAIR), 0.001);
    }

    @Test
    @DisplayName("TC15 maxLoanFor(GOOD) is 10000")
    void tc15_maxLoanGood() {
        assertEquals(10000.0, creditService.maxLoanFor(CreditRating.GOOD), 0.001);
    }

    @Test
    @DisplayName("TC16 maxLoanFor(VERY_GOOD) is 25000")
    void tc16_maxLoanVeryGood() {
        assertEquals(25000.0, creditService.maxLoanFor(CreditRating.VERY_GOOD), 0.001);
    }

    @Test
    @DisplayName("TC17 maxLoanFor(EXCELLENT) is 50000")
    void tc17_maxLoanExcellent() {
        assertEquals(50000.0, creditService.maxLoanFor(CreditRating.EXCELLENT), 0.001);
    }

    //           --------Rule 1 Tests------
    @Test
    @DisplayName("TC18 checkCredit(null) fails with 'Account not found'")
    void tc18_nullAccountNumber() {
        CreditCheckResult result = creditService.checkCredit(null);
        assertFailed(result, CreditScoreService.ACCOUNT_NOT_FOUND);
        assertEquals(0, bureau.calls, "bureau must not be called because account number is null");
    }

    @Test
    @DisplayName("TC19 checkCredit(blank) fails with 'Account not found'")
    void tc19_blankAccountNumber() {
        CreditCheckResult result = creditService.checkCredit("");
        assertFailed(result, CreditScoreService.ACCOUNT_NOT_FOUND);
        assertEquals(0, bureau.calls, "bureau must not be called, because account number is empty");
    }

    @Test
    @DisplayName("TC20 checkCredit(999) fails with 'Account not found'")
    void tc20_unknownAccount() {
        CreditCheckResult result = creditService.checkCredit("999");
        assertFailed(result, CreditScoreService.ACCOUNT_NOT_FOUND);
        assertEquals(0, bureau.calls, "bureau must not be called,because account doesnt exist");
    }
    //           --------Rule 2 Tests------

    @Test
    @DisplayName("TC21 Unverified account is not allowed a credit check")
        //account is still not approved shouldn't be allowed to check credit
    void tc21_unverifiedNotAllowed() {
        bureau.scoreToReturn = 750;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertFailed(result, CreditScoreService.NOT_ALLOWED);
        assertEquals(0, bureau.calls, "bureau must not be called");
    }

    @Test
    @DisplayName("TC22 Suspended account is not allowed a credit check")
    void tc22_suspendedNotAllowed() {
        makeVerified();
        assertTrue(accountService.reportViolation(ACC), "reportViolation should succeed");
        bureau.scoreToReturn = 750;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertFailed(result, CreditScoreService.NOT_ALLOWED);
        assertEquals(0, bureau.calls, "bureau must not be called");
    }

    @Test
    @DisplayName("TC23 Closed account is not allowed a credit check")
    void tc23_closedNotAllowed() {
        makeVerified();
        assertTrue(accountService.adminClose(ACC), "precondition: account should become Closed");
        bureau.scoreToReturn = 750;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertFailed(result, CreditScoreService.NOT_ALLOWED);
        assertEquals(0, bureau.calls, "bureau must not be called");
    }

    // ----------rule 3 tests-------------
    @Test
    @DisplayName("TC24 bureau returns 900 -> 'Invalid credit score'")
    void tc24_bureauScoreAboveRange() {
        makeVerified();
        bureau.scoreToReturn = 900;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertFailed(result, CreditScoreService.INVALID_SCORE);
    }
    //-------Rules4-6-----------

    @Test
    @DisplayName("TC25 Verified, score 450 -> POOR, not eligible, max 0")
    void tc25_poorScore() {
        makeVerified();
        bureau.scoreToReturn = 450;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertTrue(result.isSuccess());
        assertEquals(CreditRating.POOR, result.getRating());
        assertFalse(result.isLoanEligible());
        assertEquals(0.0, result.getMaxLoanAmount(), 0.001);
    }

    @Test
    @DisplayName("TC26 Verified, score 669 -> FAIR, not eligible, max 0 (just below loan threshold)")
    void tc26_fairScoreJustBelowThreshold() {
        makeVerified();
        bureau.scoreToReturn = 669;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertTrue(result.isSuccess());
        assertEquals(CreditRating.FAIR, result.getRating());
        assertFalse(result.isLoanEligible());
        assertEquals(0.0, result.getMaxLoanAmount(), 0.001);
    }

    @Test
    @DisplayName("TC27 Verified, score 670 -> GOOD, eligible, max 10000 (loan threshold)")
    void tc27_goodScoreAtThreshold() { //Most complete check
        makeVerified();
        bureau.scoreToReturn = 670;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertTrue(result.isSuccess());
        assertEquals(670, result.getScore());
        assertEquals(CreditRating.GOOD, result.getRating());
        assertTrue(result.isLoanEligible());
        assertEquals(10000.0, result.getMaxLoanAmount(), 0.001);
        assertEquals(CreditScoreService.CHECK_COMPLETED, result.getMessage());
        assertEquals(1, bureau.calls, "bureau called exactly once");
        assertEquals(ACC, bureau.lastAccountNumber, "bureau asked about the right account");
    }

    @Test
    @DisplayName("TC28 Verified, score 820 -> EXCELLENT, eligible, max 50000")
    void tc28_excellentScore() {
        makeVerified();
        bureau.scoreToReturn = 820;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertTrue(result.isSuccess());
        assertEquals(CreditRating.EXCELLENT, result.getRating());
        assertTrue(result.isLoanEligible());
        assertEquals(50000.0, result.getMaxLoanAmount(), 0.001);
    }

    @Test
    @DisplayName("TC29 bureau returns 299 -> 'Invalid credit score'")
    void tc29_bureauScoreBelowRange() {
        makeVerified();
        bureau.scoreToReturn = 299;
        CreditCheckResult result = creditService.checkCredit(ACC);
        assertFailed(result, CreditScoreService.INVALID_SCORE);
    }


    private void assertFailed(CreditCheckResult result, String expectedMessage) {
        assertNotNull(result, "result must never return null");
        assertFalse(result.isSuccess(), "Check should fail");
        assertEquals(expectedMessage, result.getMessage());
        assertNull(result.getRating(), "Failed check should not return a rating");
        assertFalse(result.isLoanEligible(), "Failed check should not be eligible for loan");
        assertEquals(0.0, result.getMaxLoanAmount(), 0.001);
    }
}
