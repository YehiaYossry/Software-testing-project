package bank;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.Select;

/** UI check 3: input validation errors are displayed. */
class UiValidationTest extends UiTestBase {

    /** Message is shown in a red box and the balance did not change. */
    private void checkError(String message, String expected, String balance) {
        assertEquals(expected, message);
        assertTrue(cssClass("notification").contains("error"));
        assertEquals(balance, text("current-balance"));
    }

    // ---------- amount field ----------

    @Test
    void ui17_emptyAmount() {
        openTransaction("1001", "deposit");
        checkError(submit(""), "Amount is required", "1000.00");
    }

    @Test
    void ui18_spacesOnlyAmount() {
        openTransaction("1001", "deposit");
        checkError(submit("   "), "Amount is required", "1000.00");
    }

    @Test
    void ui19_amountNotNumber() {
        openTransaction("1001", "deposit");
        checkError(submit("abc"), "Amount must be a number", "1000.00");
    }

    @Test
    void ui20_amountZero() {
        openTransaction("1001", "deposit");
        checkError(submit("0"), "Amount must be greater than zero", "1000.00");
    }

    @Test
    void ui21_amountNegative() {
        openTransaction("1001", "deposit");
        checkError(submit("-50"), "Amount must be greater than zero", "1000.00");
    }

    @Test
    void ui22_amountTooManyDecimals() {
        openTransaction("1001", "deposit");
        checkError(submit("10.555"), "Amount can have at most 2 decimal places", "1000.00");
    }

    @Test
    void ui23_validDeposit() {
        openTransaction("1001", "deposit");
        assertEquals("Deposit successful", submit("100"));
        assertTrue(cssClass("notification").contains("success"));
        assertEquals("1100.00", text("current-balance"));
        assertEquals("", value("amount"));          // field is cleared after success
    }

    // ---------- withdraw ----------

    @Test
    void ui24_withdrawMoreThanBalance() {
        openTransaction("1001", "withdraw");
        checkError(submit("1500"), "Insufficient funds", "1000.00");
    }

    @Test
    void ui25_withdrawWholeBalance() {
        openTransaction("1001", "withdraw");
        assertEquals("Withdrawal successful", submit("1000"));
        assertEquals("0.00", text("current-balance"));
    }

    @Test
    void ui26_validWithdraw() {
        openTransaction("1001", "withdraw");
        assertEquals("Withdrawal successful", submit("100"));
        assertEquals("900.00", text("current-balance"));
    }

    // ---------- transfer ----------

    @Test
    void ui27_transferWithoutTarget() {
        openTransaction("1001", "transfer");
        checkError(transfer("", "100"), "Target account is required", "1000.00");
    }

    @Test
    void ui28_transferToSameAccount() {
        openTransaction("1001", "transfer");
        checkError(transfer("1001", "100"), "Cannot transfer to the same account", "1000.00");
    }

    @Test
    void ui29_transferToUnknownAccount() {
        openTransaction("1001", "transfer");
        checkError(transfer("9999", "100"), "Target account not found", "1000.00");
    }

    @Test
    void ui30_transferToSuspendedAccount() {
        openTransaction("1001", "transfer");
        checkError(transfer("1002", "100"), "Target account cannot receive transfers", "1000.00");
    }

    @Test
    void ui31_transferMoreThanBalance() {
        openTransaction("1001", "transfer");
        checkError(transfer("1005", "5000"), "Insufficient funds", "1000.00");
    }

    @Test
    void ui32_transferAtLimit() {
        openTransaction("1005", "transfer");
        assertEquals("Transfer successful", transfer("1001", "5000"));
        assertEquals("2000.00", text("current-balance"));
    }

    @Test
    void ui33_transferOverLimit() {
        openTransaction("1005", "transfer");
        checkError(transfer("1001", "5000.01"), "Transfer limit exceeded (max 5000.00)", "7000.00");
    }

    @Test
    void ui34_transferFieldsAppear() {
        openTransaction("1001", "deposit");
        assertFalse(el("target-row").isDisplayed());

        new Select(el("txn-type")).selectByValue("transfer");
        assertTrue(el("target-row").isDisplayed());
        assertTrue(el("limit-hint").isDisplayed());
    }

    // ---------- login ----------

    @Test
    void ui35_wrongPassword() {
        login("1001", "wrong");
        assertEquals("Invalid account number or password", notification());
        assertTrue(cssClass("notification").contains("error"));
        assertTrue(driver.getCurrentUrl().contains("index.html"));
    }

    @Test
    void ui36_unknownAccount() {
        login("9999", "pass9999");
        assertEquals("Invalid account number or password", notification());
    }
}
