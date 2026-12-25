# UI Testing: Test Cases (Selenium)

Section C of the term project. The tests check the three things the project asks for:
the **status label** is shown correctly, **buttons are disabled by state**, and **input
validation errors are displayed**. A fourth group checks navigation, and a fifth group
proves each bug in the bug list.

## How to run

1. Chrome must be installed. Selenium downloads the matching ChromeDriver by itself the
   first time (internet needed once).
2. In IntelliJ, open the Maven panel and click the **Reload** button so the new Selenium
   dependency in `pom.xml` is downloaded.
3. Right-click `src/test/java/bank/UiStatusLabelTest` (or any `Ui...Test` class) and choose
   **Run**. To run every test in the project, use Maven: **Lifecycle → test**.
4. To watch the browser, set `HEADLESS = false` in `UiTestBase.java`.

Before every test, `UiTestBase` resets the demo data, so each test starts from:

| Account | Name | Password | Balance | Status |
|---|---|---|---|---|
| 1001 | Ahmed Hassan | pass1001 | 1000.00 | Verified |
| 1002 | Mona Adel | pass1002 | 500.00 | Suspended |
| 1003 | Omar Khaled | pass1003 | 0.00 | Closed |
| 1004 | Sara Ali | pass1004 | 200.00 | Unverified |
| 1005 | Youssef Samir | pass1005 | 7000.00 | Verified |

## Test classes

| File | What it checks | Tests |
|---|---|---|
| `UiTestBase.java` | Shared setup: opens Chrome, resets data, helper methods | - |
| `UiStatusLabelTest.java` | Status label rendering | UI01-UI08 |
| `UiButtonStateTest.java` | Buttons enabled/disabled by state | UI09-UI16 |
| `UiValidationTest.java` | Validation error messages | UI17-UI36 |
| `UiNavigationTest.java` | Moving between pages, statement | UI37-UI42 |
| `UiBugTest.java` | One test per bug in the bug list | BUG01-BUG10 |

Total: **52 tests**.

## 1. Status label (`UiStatusLabelTest`)

| ID | Precondition | Steps / input | Expected result | Actual |
|---|---|---|---|---|
| UI01 | 1001 is Verified | Log in as 1001 | Label "Verified", class `status-Verified` (green) | Pass |
| UI02 | 1002 is Suspended | Log in as 1002 | Label "Suspended", class `status-Suspended` (yellow) | Pass |
| UI03 | 1003 is Closed | Log in as 1003 | Label "Closed", class `status-Closed` (grey) | Pass |
| UI04 | 1004 is Unverified | Log in as 1004 | Label "Unverified", class `status-Unverified` (blue) | Pass |
| UI05 | - | Log in as 1001 | Name "Ahmed Hassan", number "1001", balance "1000.00" | Pass |
| UI06 | 1001 is Verified | Admin: select 1001, click Report Violation; then log in as 1001 | Message "Account suspended"; dashboard label "Suspended" | Pass |
| UI07 | 1004 is Unverified | Admin: select 1004, click Verify | Green "Account verified"; status label and table row show "Verified" | Pass |
| UI08 | 1003 is Closed | Admin: select 1003, click Verify | Red "Illegal transition: Verify is not allowed from Closed"; status stays "Closed" | Pass |

## 2. Buttons by state (`UiButtonStateTest`)

| ID | Precondition | Steps / input | Expected result | Actual |
|---|---|---|---|---|
| UI09 | 1001 Verified | Log in | Deposit, Withdraw, Transfer **enabled** | Pass |
| UI10 | 1002 Suspended | Log in | Deposit, Withdraw, Transfer **disabled** | Pass |
| UI11 | 1003 Closed | Log in | Deposit, Withdraw, Transfer **disabled** | Pass |
| UI12 | 1004 Unverified | Log in | Deposit, Withdraw, Transfer **disabled** | Pass |
| UI13 | - | Log in as 1001, 1002, 1003, 1004 | View Statement **enabled** in every state | Pass |
| UI14 | 1002 Suspended | Log in | Message "Account is Suspended: view only" | Pass |
| UI15 | 1002 Suspended | Open `transaction.html?type=deposit` directly | Submit **disabled** (dashboard cannot be bypassed) | Pass |
| UI16 | 1001 Verified | Open the transaction page | Submit **enabled** | Pass |

## 3. Validation errors (`UiValidationTest`)

All tests run on the transaction page. "Unchanged" means the balance shown is still the
starting balance and the message box is red.

| ID | Precondition | Steps / input | Expected result | Actual |
|---|---|---|---|---|
| UI17 | 1001, deposit | Amount empty | "Amount is required", unchanged | Pass |
| UI18 | 1001, deposit | Amount "   " (spaces) | "Amount is required", unchanged | Pass |
| UI19 | 1001, deposit | Amount "abc" | "Amount must be a number", unchanged | Pass |
| UI20 | 1001, deposit | Amount "0" | "Amount must be greater than zero", unchanged | Pass |
| UI21 | 1001, deposit | Amount "-50" | "Amount must be greater than zero", unchanged | Pass |
| UI22 | 1001, deposit | Amount "10.555" | "Amount can have at most 2 decimal places", unchanged | Pass |
| UI23 | 1001, deposit | Amount "100" | Green "Deposit successful", balance 1100.00, field cleared | Pass |
| UI24 | 1001, withdraw | Amount "1500" | "Insufficient funds", unchanged | Pass |
| UI25 | 1001, withdraw | Amount "1000" (whole balance) | "Withdrawal successful", balance 0.00 | Pass |
| UI26 | 1001, withdraw | Amount "100" | "Withdrawal successful", balance 900.00 | Pass |
| UI27 | 1001, transfer | Target empty, amount 100 | "Target account is required", unchanged | Pass |
| UI28 | 1001, transfer | Target 1001, amount 100 | "Cannot transfer to the same account", unchanged | Pass |
| UI29 | 1001, transfer | Target 9999, amount 100 | "Target account not found", unchanged | Pass |
| UI30 | 1001, transfer | Target 1002 (Suspended), amount 100 | "Target account cannot receive transfers", unchanged | Pass |
| UI31 | 1001, transfer | Target 1005, amount 5000 | "Insufficient funds", unchanged | Pass |
| UI32 | 1005, transfer | Target 1001, amount 5000 (limit) | "Transfer successful", balance 2000.00 | Pass |
| UI33 | 1005, transfer | Target 1001, amount 5000.01 | "Transfer limit exceeded (max 5000.00)", balance 7000.00 | Pass |
| UI34 | 1001, deposit page | Change type to Transfer | Target field and "Maximum per transfer" hint appear | Pass |
| UI35 | Login page | 1001 / wrong | Red "Invalid account number or password", stays on login page | Pass |
| UI36 | Login page | 9999 / pass9999 | "Invalid account number or password" | Pass |

## 4. Navigation (`UiNavigationTest`)

| ID | Precondition | Steps / input | Expected result | Actual |
|---|---|---|---|---|
| UI37 | - | Log in as 1001 | Dashboard opens | Pass |
| UI38 | Not logged in | Open `dashboard.html` | Sent back to the login page | Pass |
| UI39 | Logged in as 1001 | Click Logout, then open `dashboard.html` | Login page both times | Pass |
| UI40 | Logged in as 1001 | Click Deposit | Transaction page with type "deposit" | Pass |
| UI41 | 1001 | Deposit 100, click Back, click View Statement | Balance 1100.00; row: DEPOSIT, 100.00, 1100.00, Cash deposit | Pass |
| UI42 | 1005, no transactions | Click View Statement | "No transactions yet." | Pass |

## 5. Bug tests (`UiBugTest`)

Each test passes because it checks what the page does **today**. Details are in
`UI_Bug_List.md`.

| ID | Steps / input | Wrong behaviour the test proves | Actual |
|---|---|---|---|
| BUG01 | 1001 deposits 99999999999999999999 | Accepted; balance shows 100000000000000000000.00 (the original 1000 is lost) | Pass |
| BUG02 | Login with both fields empty | Says "Invalid account number or password" instead of "required" | Pass |
| BUG03 | Open admin page without logging in, close 1001 | Works: "Account closed" | Pass |
| BUG04 | Admin: close 1005 | Closed at once, no confirmation | Pass |
| BUG05 | Log in as 1002 | "View only" info shown in a red error box | Pass |
| BUG06 | Click View Statement twice | Statement stays open; no way to hide it | Pass |
| BUG07 | Transfer 100 from 1001, open statement | Type shown as "TRANSFER_OUT" | Pass |
| BUG08 | Dashboard open, account suspended meanwhile | Label still "Verified" and buttons enabled until reload | Pass |
| BUG09 | Deposit "+100" then "100." | Both accepted | Pass |
| BUG10 | Open login page | Every demo password is printed on the page | Pass |
