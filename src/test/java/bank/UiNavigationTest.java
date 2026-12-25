package bank;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Moving between pages: login, logout, dashboard buttons, statement. */
class UiNavigationTest extends UiTestBase {

    @Test
    void ui37_loginOpensDashboard() {
        loginAs("1001");
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }

    @Test
    void ui38_dashboardNeedsLogin() {
        open("dashboard.html");
        waitForPage("index.html");
        assertTrue(driver.getCurrentUrl().contains("index.html"));
    }

    @Test
    void ui39_logout() {
        loginAs("1001");
        el("btn-logout").click();
        waitForPage("index.html");

        open("dashboard.html");             // cannot go back in after logout
        waitForPage("index.html");
        assertTrue(driver.getCurrentUrl().contains("index.html"));
    }

    @Test
    void ui40_depositButtonOpensTransactionPage() {
        loginAs("1001");
        el("btn-deposit").click();
        waitForPage("transaction.html?type=deposit");
        assertEquals("deposit", value("txn-type"));
    }

    @Test
    void ui41_statementShowsDeposit() {
        openTransaction("1001", "deposit");
        submit("100");
        el("btn-back").click();
        waitForPage("dashboard.html");
        assertEquals("1100.00", value("balance"));

        el("btn-statement").click();
        List<WebElement> cells = driver.findElements(By.cssSelector("#statement-row-0 td"));
        assertEquals("DEPOSIT", cells.get(0).getText());
        assertEquals("100.00", cells.get(1).getText());
        assertEquals("1100.00", cells.get(2).getText());
        assertEquals("Cash deposit", cells.get(3).getText());
    }

    @Test
    void ui42_emptyStatement() {
        loginAs("1005");
        el("btn-statement").click();
        assertTrue(el("statement-empty").isDisplayed());
        assertEquals("No transactions yet.", text("statement-empty"));
    }
}
