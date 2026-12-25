# UI Bug List

Found by analysing the GUI files (`gui/*.html`, `gui/js/bank.js`) and confirmed in Chrome.
Every bug except BUG11 has an automated test in `UiBugTest.java` that reproduces it.

Severity: **High** = wrong data or a security hole, **Medium** = can mislead the user or
cause a mistake, **Low** = cosmetic or minor annoyance.

| ID | Page | Title | Steps to reproduce | Expected | Actual | Severity | Test |
|---|---|---|---|---|---|---|---|
| BUG01 | Transaction | No maximum deposit; huge amounts corrupt the balance | Log in as 1001 (balance 1000), deposit `99999999999999999999` | Rejected with an error (amount too large) | "Deposit successful"; balance shows `100000000000000000000.00`, so the original 1000 has disappeared | High | `bug01_noMaximumDepositBreaksBalance` |
| BUG02 | Login | Misleading message for empty fields | Leave both fields empty, click Login | "Account number is required" / "Password is required" | "Invalid account number or password" | Low | `bug02_emptyLoginGivesMisleadingMessage` |
| BUG03 | Admin | Admin panel needs no login | Open `admin.html` directly, select 1001, click Close Account | Admin login required | Page opens for anyone and the account is closed | High | `bug03_adminPageHasNoLogin` |
| BUG04 | Admin | Close Account has no confirmation | Admin page, select 1005, click Close Account | "Are you sure?" dialog, because closing cannot be undone | Account closed with one click | Medium | `bug04_closeAccountHasNoConfirmation` |
| BUG05 | Dashboard | Information shown as an error | Log in as 1002 (Suspended) | Neutral or warning style for "view only" | Red error box, as if something failed | Low | `bug05_viewOnlyInfoShownAsError` |
| BUG06 | Dashboard | Statement cannot be hidden | Log in as 1001, click View Statement twice | Second click hides it (or a Hide button) | Stays open; button text never changes | Low | `bug06_statementCannotBeHidden` |
| BUG07 | Dashboard | Statement shows internal codes | Transfer 100 from 1001 to 1005, open statement | "Transfer out" | "TRANSFER_OUT" | Low | `bug07_statementShowsRawCodes` |
| BUG08 | Dashboard | Page not updated after a status change | Log in as 1001; admin suspends 1001 while the dashboard is open | Label and buttons update (or update on next action) | Label still "Verified", buttons still enabled until the page is reloaded | Medium | `bug08_dashboardNotUpdatedAfterStatusChange` |
| BUG09 | Transaction | Odd amount formats accepted | Deposit `+100`, then `100.` | Rejected, or reformatted to `100.00` | Both accepted | Low | `bug09_oddAmountFormatsAccepted` |
| BUG10 | Login | Passwords printed on the login page | Open `index.html` | No passwords shown | "1001 / pass1001 ..." listed for every account | Medium | `bug10_passwordsShownOnLoginPage` |
| BUG11 | Dashboard | Read-only fields look editable | Log in as 1001 | Name, number and balance shown as plain text | Shown inside text boxes that look like inputs, but cannot be typed in | Low | Manual (checklist M10) |

## Summary

| Severity | Count | Bugs |
|---|---|---|
| High | 2 | BUG01, BUG03 |
| Medium | 3 | BUG04, BUG08, BUG10 |
| Low | 6 | BUG02, BUG05, BUG06, BUG07, BUG09, BUG11 |
| **Total** | **11** | |
