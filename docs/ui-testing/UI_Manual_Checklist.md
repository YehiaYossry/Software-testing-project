# UI Manual Checklist (UX review)

Things that are about how the pages look and feel, which automated tests do not judge well.
Checked in Chrome at desktop size (1280 px wide) and phone size (400 px wide).
Screenshots are in `screenshots/`.

| ID | Page | Check | Result | Notes |
|---|---|---|---|---|
| M01 | All | Every page has a clear title in the browser tab | Pass | "Bank - Login", "Bank - Client Dashboard", "Bank - Transaction", "Bank - Admin Panel" |
| M02 | All | Every label is linked to its field (clicking the label focuses the field) | Pass | All `<label for>` point to an existing field |
| M03 | All | No sideways scrolling at desktop or phone width | Pass | Checked on all 4 pages at 1280 px and 400 px |
| M04 | All | Layout readable on a phone (400 px) | Pass | Buttons wrap onto a second line; nothing is cut off (`mobile_*.png`) |
| M05 | All | Error messages red, success messages green | Pass | `notification error` / `notification success` |
| M06 | Dashboard | Each status has its own label colour | Pass | Verified green, Suspended yellow, Closed grey, Unverified blue |
| M07 | Dashboard | Disabled buttons look disabled | Pass | Grey background and "not-allowed" cursor (`desktop_4_dashboard_suspended.png`) |
| M08 | All | Money always shown with 2 decimals | Pass | 1000.00, 0.00, 7000.00, statement amounts |
| M09 | Login, Transaction | Tab key moves through fields in a sensible order | Pass | Login: number → password → Login → links. Transaction: type → target → amount → Submit |
| M10 | Dashboard | Read-only values look read-only | **Fail** | Name, number and balance are in text boxes that look editable (BUG11) |
| M11 | Login, Transaction | Enter key submits the form | Pass | Works on both forms |
| M12 | Transaction | Transfer-only fields hidden for deposit and withdraw | Pass | Target field and limit hint only shown for Transfer |
| M13 | Transaction | When several fields are wrong, the user is told | Partial | Only the first error is shown (empty target + "abc" amount shows only "Target account is required") |
| M14 | Login | No sensitive data shown on the page | **Fail** | Demo passwords are listed (BUG10) |
| M15 | Admin | Dangerous action is clearly marked | Pass | Close Account is red |
| M16 | Admin | Dangerous action asks for confirmation | **Fail** | No confirmation (BUG04) |

Result: 12 pass, 1 partial, 3 fail. The failures are in the bug list.
