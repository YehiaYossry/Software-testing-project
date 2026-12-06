# Banking System: System Under Test

The code the team tests in the Software Testing term project (Fall 2026).
The instructor provided only `Account`; everything else here was written to
match the project description so testing can start. It contains **no tests**
and **no Credit Score feature** (that one is built separately with TDD).

## Requirements

- Java 17 or newer (built and checked on Java 21)
- Maven 3.8 or newer
- Any modern browser for the GUI pages (Chrome + ChromeDriver for Selenium)

## How to run

```bash
mvn test                 # compile and run all JUnit 5 tests in src/test/java
mvn test -Dtest=AccountTest            # run one test class
```

After `mvn test`, the JaCoCo coverage report is at
`target/site/jacoco/index.html` (line and branch coverage per class and method;
there is also `jacoco.xml` and `jacoco.csv` in the same folder for the report).

Put test classes in `src/test/java/bank/` (package `bank`) so they can also
reach package-private methods such as `ClientController.validateAmount`.

### GUI

Open `gui/index.html` in a browser (double-click it, or use a `file:///` URL
in Selenium). No server is needed. Pages:

| Page | File | Purpose |
|---|---|---|
| Login | `gui/index.html` | account number + password |
| Client dashboard | `gui/dashboard.html` | name, account number, balance, status label, buttons, statement |
| Transaction | `gui/transaction.html?type=deposit\|withdraw\|transfer` | amount (and target account for transfer) |
| Admin panel | `gui/admin.html` | Verify / Violation / Appeal / Close transitions |

Data is kept in the browser's `localStorage`. Click **Reset demo data** on the
login page (or run `Bank.resetData()` with Selenium's `executeScript`) before
each UI test so every test starts from the same accounts.

## Project layout

```
src/main/java/bank/
  Account.java                 instructor's code, unchanged (only "package bank;" added)
  AccountStatus.java           "Unverified", "Verified", "Suspended", "Closed"
  ClientAccount.java           account record: number, name, password, status, statement, wraps Account
  AccountRepository.java       repository interface (the "database"), easy to mock
  InMemoryAccountRepository.java  in-memory implementation
  AccountService.java          state transitions, state rules, deposit/withdraw/transfer
  TransactionProcessor.java    validates and dispatches transactions, batch loop (white-box target)
  ClientController.java        validates GUI input, returns GUI messages (integration target)
  Transaction.java, TransactionType.java, TransactionResult.java, BatchResult.java,
  StatementEntry.java, DashboardView.java
  SampleData.java              the same 5 demo accounts as the GUI
gui/
  index.html, dashboard.html, transaction.html, admin.html, js/bank.js, css/style.css
```

Call flow (integration testing): **GUI → ClientController → TransactionProcessor
→ AccountService → AccountRepository + Account**.

## Demo accounts (Java `SampleData` and GUI)

| Number | Password | Name | Balance | Status |
|---|---|---|---|---|
| 1001 | pass1001 | Ahmed Hassan | 1000.00 | Verified |
| 1002 | pass1002 | Mona Adel | 500.00 | Suspended |
| 1003 | pass1003 | Omar Khaled | 0.00 | Closed |
| 1004 | pass1004 | Sara Ali | 200.00 | Unverified |
| 1005 | pass1005 | Youssef Samir | 7000.00 | Verified |

## Assumptions (the PDF does not specify these)

**States and transitions** (`AccountService`)

| Event | From | To | Method |
|---|---|---|---|
| Verify | Unverified | Verified | `verify(n)` |
| Violation | Verified | Suspended | `reportViolation(n)` |
| Appeal | Suspended | Verified | `appeal(n)` |
| AdminAction | Verified, Suspended | Closed | `adminClose(n)` |

- Any other transition is illegal: the method returns `false` and the status does not change.
- Closed is a final state; nothing leaves it.
- An Unverified account cannot be closed: AdminAction only starts from Verified or Suspended
  (`adminClose` returns `false` and the GUI shows "Illegal transition: AdminAction is not allowed from Unverified").
- New accounts (`openAccount`) start as Unverified. Opening fails for a blank or
  duplicate number or a negative initial balance.

**What each state may do** (service, controller and GUI all apply this)

| State | Deposit | Withdraw | Transfer (send) | Receive transfer | View / Statement |
|---|---|---|---|---|---|
| Verified | yes | yes | yes | yes | yes |
| Unverified | no | no | no | no | yes |
| Suspended | no | no | no | no | yes |
| Closed | no | no | no | no | yes |

- All states can log in, so a Suspended or Closed client can still view the account.
- On the dashboard, Deposit/Withdraw/Transfer are disabled unless the status is Verified;
  View Statement is always enabled.

**Transfers**

- Transfer limit: `AccountService.TRANSFER_LIMIT = 5000.00` per single transfer.
  5000.00 is allowed, 5000.01 is rejected ("Transfer limit exceeded (max 5000.00)").
- No daily limit, no fees.
- Cannot transfer to the same account. Both accounts must exist and be Verified.
- The source needs balance ≥ amount (a transfer of the full balance is allowed).
- Check order: amount > 0 → limit → same account → source exists → target exists →
  source state → target state → funds.

**Amount input** (`ClientController.validateAmount` and `gui/js/bank.js`)

- Required; plain decimal number only (`100`, `100.5`, `.5`). Text, `1e3`, `10d`, `NaN` are rejected.
- Must be greater than zero.
- At most 2 decimal places.

**Batch processing** (`TransactionProcessor.processBatch`)

- Transactions run in order. Once 3 have failed (`MAX_FAILURES_PER_BATCH`), the batch
  stops and the rest are counted as skipped. Earlier successful ones are not undone.
- An empty or null list returns an empty summary.

**Other**

- The in-memory repository stands in for the database; nothing is saved to disk.
- Passwords are plain text (it is a test fixture, not a real bank).
- The admin page has no login.
- The GUI does not call Java: `gui/js/bank.js` repeats the same rules and messages in
  JavaScript so the pages work standalone for Selenium.

## Known gaps in the instructor's `Account` (left as is on purpose)

`Account` was not changed, because the black-box and mutation tasks are based on
that exact code. Things your tests can point out:

- `deposit` works while Suspended (the state table says Suspended is view only).
- `withdraw` accepts zero and negative amounts (a negative withdrawal increases the balance).
- `setStatus` accepts any string, including `null` or `"Banana"`; a `null` status
  makes `deposit`/`withdraw` throw `NullPointerException`.
- There is no `getStatus()`, and no check against Unverified.
- `balance` is a `double`, so amounts like 0.1 + 0.2 are not exact.

`AccountService` guards against these (it checks the state and the amount before
calling `Account`), so the bugs show up when testing `Account` directly.

## GUI element ids (for Selenium)

**Login (`index.html`)**: `account-number`, `password`, `btn-login`, `notification`,
`link-reset-data`, `link-admin`

**Dashboard (`dashboard.html`)**: `client-name`, `account-number`, `balance`,
`status-label` (class `status-<Status>`), `btn-deposit`, `btn-withdraw`, `btn-transfer`,
`btn-statement`, `btn-logout`, `notification`, `statement-section`, `statement-table`,
`statement-body` (rows `statement-row-0`, `statement-row-1`, …), `statement-empty`

**Transaction (`transaction.html`)**: `txn-type` (deposit / withdraw / transfer),
`txn-account`, `current-balance`, `target-row`, `target-account`, `amount`,
`limit-hint`, `btn-submit`, `btn-back`, `notification`

**Admin (`admin.html`)**: `admin-account`, `admin-status`, `btn-verify`,
`btn-violation`, `btn-appeal`, `btn-close`, `notification`, `accounts-table`,
`accounts-body` (rows `account-row-<number>`)

The notification box gets class `notification success` or `notification error`.

## Messages

| Situation | Message |
|---|---|
| Login OK / failed | `Login successful` / `Invalid account number or password` |
| Success | `Deposit successful`, `Withdrawal successful`, `Transfer successful` |
| Amount empty | `Amount is required` |
| Amount not a number | `Amount must be a number` |
| Amount ≤ 0 | `Amount must be greater than zero` |
| More than 2 decimals | `Amount can have at most 2 decimal places` |
| Transfer target empty | `Target account is required` |
| Unknown account / target | `Account not found` / `Target account not found` |
| Wrong state | `Operation not allowed for this account status` |
| Target not Verified | `Target account cannot receive transfers` |
| Not enough money | `Insufficient funds` |
| Over 5000.00 | `Transfer limit exceeded (max 5000.00)` |
| Same account | `Cannot transfer to the same account` |
| Admin, legal | `Account verified`, `Account suspended`, `Appeal approved`, `Account closed` |
| Admin, illegal | `Illegal transition: <Event> is not allowed from <Status>` |