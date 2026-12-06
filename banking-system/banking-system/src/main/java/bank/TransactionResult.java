package bank;

/** Outcome of a deposit, withdrawal or transfer. */
public enum TransactionResult {
    SUCCESS,
    INVALID_REQUEST,        // missing transaction, type or target account
    INVALID_AMOUNT,         // zero, negative or not a number
    ACCOUNT_NOT_FOUND,
    TARGET_NOT_FOUND,
    ACCOUNT_NOT_ALLOWED,    // the account's state does not allow this action
    TARGET_NOT_ALLOWED,     // the receiving account cannot receive money
    INSUFFICIENT_FUNDS,
    LIMIT_EXCEEDED,         // transfer above AccountService.TRANSFER_LIMIT
    SAME_ACCOUNT            // transfer to the same account
}
