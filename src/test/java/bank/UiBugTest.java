package bank;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/**
 * Each test proves one bug from the UI bug list (docs/ui-testing/UI_Bug_List.md).
 * The tests PASS because they check what the page does today (the wrong behaviour).
 * If a bug is fixed later, its test will fail and should be updated.
 */
class UiBugTest extends UiTestBase {

    @Test
    void bug01_noMaximumDepositBreaksBalance() {
        // 1000 + 99999999999999999999 should end in ...1000.00, but the 1000 is lost
        openTransaction("1001", "deposit");
        assertEquals("Deposit successful", submit("99999999999999999999"));
        assertEquals("100000000000000000000.00", text("current-balance"));
    }

    @Test
    void bug02_emptyLoginGivesMisleadingMessage() {
        // Empty fields should say "required", not "invalid"
        login("", "");
        assertEquals("Invalid account number or password", notification());
    }

    @Test
    void bug03_adminPageHasNoLogin() {
        // Nobody is logged in, yet the admin page opens and can close an account
        open("admin.html");
        assertEquals("Account State Management", text("page-title"));
        new Select(el("admin-account")).selectByValue("1001");
        el("btn-close").click();
        assertEquals("Account closed", notification());
    }

    @Test
    void bug04_closeAccountHasNoConfirmation() {
        // One click closes the account for good: no "Are you sure?" dialog
        open("admin.html");
        new Select(el("admin-account")).selectByValue("1005");
        el("btn-close").click();
        assertEquals("Closed", text("admin-status"));
    }

    @Test
    void bug05_viewOnlyInfoShownAsError() {
        // An information message is styled red like an error
        loginAs("1002");
        assertEquals("Account is Suspended: view only", notification());
        assertTrue(cssClass("notification").contains("error"));
    }

    @Test
    void bug06_statementCannotBeHidden() {
        loginAs("1001");
        el("btn-statement").click();
        el("btn-statement").click();       // second click does not hide it
        assertTrue(el("statement-section").isDisplayed());
        assertEquals("View Statement", text("btn-statement"));
    }

    @Test
    void bug07_statementShowsRawCodes() {
        // Shows "TRANSFER_OUT" instead of readable text such as "Transfer out"
        openTransaction("1001", "transfer");
        transfer("1005", "100");
        el("btn-back").click();
        waitForPage("dashboard.html");
        el("btn-statement").click();
        assertEquals("TRANSFER_OUT",
                driver.findElement(By.cssSelector("#statement-row-0 td")).getText());
    }

    @Test
    void bug08_dashboardNotUpdatedAfterStatusChange() {
        // The admin suspends 1001 while the client's dashboard is open
        loginAs("1001");
        js("Bank.reportViolation('1001');");
        assertEquals("Verified", text("status-label"));       // still shows the old status
        assertTrue(el("btn-deposit").isEnabled());            // and the buttons stay enabled

        driver.navigate().refresh();                          // only a reload fixes it
        assertEquals("Suspended", text("status-label"));
        assertFalse(el("btn-deposit").isEnabled());
    }

    @Test
    void bug09_oddAmountFormatsAccepted() {
        openTransaction("1001", "deposit");
        assertEquals("Deposit successful", submit("+100"));
        assertEquals("Deposit successful", submit("100."));
        assertEquals("1200.00", text("current-balance"));
    }

    @Test
    void bug10_passwordsShownOnLoginPage() {
        open("index.html");
        assertTrue(driver.findElement(By.tagName("body")).getText().contains("1001 / pass1001"));
    }
}
