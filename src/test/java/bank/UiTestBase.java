package bank;

import java.nio.file.Paths;
import java.time.Duration;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared setup for all UI tests.
 * Opens Chrome once per test class, and resets the demo data before every test
 * so each test starts from the same 5 accounts:
 * 1001 Verified (1000), 1002 Suspended (500), 1003 Closed (0),
 * 1004 Unverified (200), 1005 Verified (7000). Password = "pass" + number.
 */
abstract class UiTestBase {

    /** Set to false to watch the browser while the tests run. */
    static final boolean HEADLESS = true;

    static WebDriver driver;
    static WebDriverWait wait;

    @BeforeAll
    static void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (HEADLESS) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    @AfterAll
    static void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @BeforeEach
    void resetData() {
        open("index.html");
        js("Bank.resetData(); sessionStorage.clear();");
    }

    // ---------- helpers ----------

    /** file:/// address of a page in the gui folder. */
    static String page(String file) {
        return Paths.get("gui", file).toAbsolutePath().toUri().toString();
    }

    void open(String file) {
        driver.get(page(file));
    }

    Object js(String script) {
        return ((JavascriptExecutor) driver).executeScript(script);
    }

    WebElement el(String id) {
        return driver.findElement(By.id(id));
    }

    String text(String id) {
        return el(id).getText();
    }

    /** Value of an input field. */
    String value(String id) {
        return el(id).getDomProperty("value");
    }

    String cssClass(String id) {
        return el(id).getDomAttribute("class");
    }

    /** Clears a field and types the text (an empty text leaves the field empty). */
    void type(String id, String text) {
        el(id).clear();
        if (!text.isEmpty()) {
            el(id).sendKeys(text);
        }
    }

    /** Types the account number and password and clicks Login. */
    void login(String number, String password) {
        open("index.html");
        type("account-number", number);
        type("password", password);
        el("btn-login").click();
    }

    /** Logs in with the correct password and waits for the dashboard. */
    void loginAs(String number) {
        login(number, "pass" + number);
        waitForPage("dashboard.html");
    }

    /** Logs in and opens the transaction page (type = deposit, withdraw or transfer). */
    void openTransaction(String number, String type) {
        loginAs(number);
        driver.get(page("transaction.html") + "?type=" + type);
    }

    /** Types an amount on the transaction page, clicks Submit and returns the message. */
    String submit(String amount) {
        type("amount", amount);
        el("btn-submit").click();
        return notification();
    }

    /** Fills the target account and amount on the transfer page and returns the message. */
    String transfer(String target, String amount) {
        type("target-account", target);
        return submit(amount);
    }

    /** Text of the notification box (waits until it is shown). */
    String notification() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("notification")));
        return text("notification");
    }

    void waitForPage(String file) {
        wait.until(ExpectedConditions.urlContains(file));
    }
}
