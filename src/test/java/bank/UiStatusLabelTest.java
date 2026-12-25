package bank;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/** UI check 1: the status label is rendered correctly. */
class UiStatusLabelTest extends UiTestBase {

    private void checkLabel(String number, String status) {
        loginAs(number);
        assertEquals(status, text("status-label"));
        assertTrue(cssClass("status-label").contains("status-" + status));
    }

    @Test
    void ui01_labelVerified() {
        checkLabel("1001", "Verified");
    }

    @Test
    void ui02_labelSuspended() {
        checkLabel("1002", "Suspended");
    }

    @Test
    void ui03_labelClosed() {
        checkLabel("1003", "Closed");
    }

    @Test
    void ui04_labelUnverified() {
        checkLabel("1004", "Unverified");
    }

    @Test
    void ui05_dashboardShowsAccountDetails() {
        loginAs("1001");
        assertEquals("Ahmed Hassan", value("client-name"));
        assertEquals("1001", value("account-number"));
        assertEquals("1000.00", value("balance"));
    }

    @Test
    void ui06_labelChangesAfterViolation() {
        // Admin reports a violation on 1001, then the client logs in
        open("admin.html");
        new Select(el("admin-account")).selectByValue("1001");
        el("btn-violation").click();
        assertEquals("Account suspended", notification());

        loginAs("1001");
        assertEquals("Suspended", text("status-label"));
    }

    @Test
    void ui07_adminVerifyUpdatesLabelAndTable() {
        open("admin.html");
        new Select(el("admin-account")).selectByValue("1004");
        el("btn-verify").click();

        assertEquals("Account verified", notification());
        assertTrue(cssClass("notification").contains("success"));
        assertEquals("Verified", text("admin-status"));
        assertEquals("Verified",
                driver.findElement(By.cssSelector("#account-row-1004 td:last-child")).getText());
    }

    @Test
    void ui08_adminIllegalTransitionShowsError() {
        // Closed -> Verify is not allowed
        open("admin.html");
        new Select(el("admin-account")).selectByValue("1003");
        el("btn-verify").click();

        assertEquals("Illegal transition: Verify is not allowed from Closed", notification());
        assertTrue(cssClass("notification").contains("error"));
        assertEquals("Closed", text("admin-status"));
    }
}
