package bank;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** UI check 2: buttons are enabled or disabled depending on the account state. */
class UiButtonStateTest extends UiTestBase {

    private void checkMoneyButtons(String number, boolean enabled) {
        loginAs(number);
        assertEquals(enabled, el("btn-deposit").isEnabled());
        assertEquals(enabled, el("btn-withdraw").isEnabled());
        assertEquals(enabled, el("btn-transfer").isEnabled());
    }

    @Test
    void ui09_verifiedButtonsEnabled() {
        checkMoneyButtons("1001", true);
    }

    @Test
    void ui10_suspendedButtonsDisabled() {
        // Same example as the project description: Transfer disabled when Suspended
        checkMoneyButtons("1002", false);
    }

    @Test
    void ui11_closedButtonsDisabled() {
        checkMoneyButtons("1003", false);
    }

    @Test
    void ui12_unverifiedButtonsDisabled() {
        checkMoneyButtons("1004", false);
    }

    @Test
    void ui13_statementAlwaysEnabled() {
        for (String number : new String[] {"1001", "1002", "1003", "1004"}) {
            loginAs(number);
            assertTrue(el("btn-statement").isEnabled(), "View Statement disabled for " + number);
        }
    }

    @Test
    void ui14_viewOnlyMessageShown() {
        loginAs("1002");
        assertEquals("Account is Suspended: view only", notification());
    }

    @Test
    void ui15_submitDisabledWhenOpenedByUrl() {
        // A Suspended client types the transaction page address directly
        openTransaction("1002", "deposit");
        assertFalse(el("btn-submit").isEnabled());
    }

    @Test
    void ui16_submitEnabledForVerified() {
        openTransaction("1001", "deposit");
        assertTrue(el("btn-submit").isEnabled());
    }
}
