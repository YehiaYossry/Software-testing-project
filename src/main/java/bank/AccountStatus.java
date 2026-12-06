package bank;

/**
 * The four states from the project's state diagram.
 * They are plain Strings so they match what Account.setStatus(...) expects.
 *
 *   Unverified --Verify--> Verified --Violation--> Suspended --Appeal--> Verified
 *   *   Verified or Suspended --AdminAction--> Closed   (Closed is final)
 */
public final class AccountStatus {

    public static final String UNVERIFIED = "Unverified";
    public static final String VERIFIED = "Verified";
    public static final String SUSPENDED = "Suspended";
    public static final String CLOSED = "Closed";

    private AccountStatus() {
    }

    /** True only for one of the four known status names (case-sensitive). */
    public static boolean isValid(String status) {
        return UNVERIFIED.equals(status)
                || VERIFIED.equals(status)
                || SUSPENDED.equals(status)
                || CLOSED.equals(status);
    }
}
