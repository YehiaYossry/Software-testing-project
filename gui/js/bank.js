/*
 * Front-end copy of the banking rules, so the HTML pages work on their own
 * (open them straight from disk, no server needed).
 * The rules and messages match the Java classes (AccountService,
 * TransactionProcessor, ClientController). Data is kept in localStorage,
 * so it survives moving between pages. Use Bank.resetData() (or the
 * "Reset demo data" link on the login page) to start again from the seed.
 */
var Bank = (function () {
  var STORAGE_KEY = "bankData";
  var SESSION_KEY = "currentAccount";
  var TRANSFER_LIMIT = 5000.0;

  var MSG = {
    LOGIN_SUCCESS: "Login successful",
    LOGIN_FAILED: "Invalid account number or password",
    DEPOSIT_SUCCESS: "Deposit successful",
    WITHDRAW_SUCCESS: "Withdrawal successful",
    TRANSFER_SUCCESS: "Transfer successful",
    AMOUNT_REQUIRED: "Amount is required",
    AMOUNT_NOT_NUMBER: "Amount must be a number",
    AMOUNT_NOT_POSITIVE: "Amount must be greater than zero",
    AMOUNT_TOO_PRECISE: "Amount can have at most 2 decimal places",
    TARGET_REQUIRED: "Target account is required",
    ACCOUNT_NOT_FOUND: "Account not found",
    TARGET_NOT_FOUND: "Target account not found",
    NOT_ALLOWED: "Operation not allowed for this account status",
    TARGET_NOT_ALLOWED: "Target account cannot receive transfers",
    INSUFFICIENT_FUNDS: "Insufficient funds",
    LIMIT_EXCEEDED: "Transfer limit exceeded (max 5000.00)",
    SAME_ACCOUNT: "Cannot transfer to the same account"
  };

  function seed() {
    return {
      "1001": { number: "1001", name: "Ahmed Hassan", password: "pass1001", balance: 1000.0, status: "Verified", statement: [] },
      "1002": { number: "1002", name: "Mona Adel", password: "pass1002", balance: 500.0, status: "Suspended", statement: [] },
      "1003": { number: "1003", name: "Omar Khaled", password: "pass1003", balance: 0.0, status: "Closed", statement: [] },
      "1004": { number: "1004", name: "Sara Ali", password: "pass1004", balance: 200.0, status: "Unverified", statement: [] },
      "1005": { number: "1005", name: "Youssef Samir", password: "pass1005", balance: 7000.0, status: "Verified", statement: [] }
    };
  }

  function load() {
    var raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      var data = seed();
      save(data);
      return data;
    }
    return JSON.parse(raw);
  }

  function save(data) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
  }

  function resetData() {
    save(seed());
    sessionStorage.removeItem(SESSION_KEY);
  }

  function isBlank(s) {
    return s === null || s === undefined || String(s).trim() === "";
  }

  function round2(n) {
    return Math.round(n * 100) / 100;
  }

  function canTransact(status) {
    return status === "Verified";
  }

  // ---- session -------------------------------------------------------

  function login(number, password) {
    if (isBlank(number) || isBlank(password)) return MSG.LOGIN_FAILED;
    var acc = load()[String(number).trim()];
    if (!acc || acc.password !== password) return MSG.LOGIN_FAILED;
    sessionStorage.setItem(SESSION_KEY, acc.number);
    return MSG.LOGIN_SUCCESS;
  }

  function logout() {
    sessionStorage.removeItem(SESSION_KEY);
  }

  function currentAccountNumber() {
    return sessionStorage.getItem(SESSION_KEY);
  }

  function getAccount(number) {
    return load()[number] || null;
  }

  function getAllAccounts() {
    var data = load();
    return Object.keys(data).map(function (k) { return data[k]; });
  }

  // ---- validation (same as ClientController.validateAmount) ------------

  function validateAmount(text) {
    if (isBlank(text)) return MSG.AMOUNT_REQUIRED;
    var t = String(text).trim();
    if (!/^[+-]?(\d+\.?\d*|\.\d+)$/.test(t)) return MSG.AMOUNT_NOT_NUMBER;
    var value = parseFloat(t);
    if (value <= 0) return MSG.AMOUNT_NOT_POSITIVE;
    var dot = t.indexOf(".");
    if (dot >= 0 && t.length - dot - 1 > 2) return MSG.AMOUNT_TOO_PRECISE;
    return null;
  }

  // ---- money movement (same rules as AccountService) -------------------

  function addEntry(acc, type, amount, description) {
    acc.statement.push({ type: type, amount: amount, balanceAfter: acc.balance, description: description });
  }

  function deposit(number, amountText) {
    var err = validateAmount(amountText);
    if (err) return err;
    var amount = parseFloat(amountText);
    var data = load();
    var acc = data[number];
    if (!acc) return MSG.ACCOUNT_NOT_FOUND;
    if (!canTransact(acc.status)) return MSG.NOT_ALLOWED;
    acc.balance = round2(acc.balance + amount);
    addEntry(acc, "DEPOSIT", amount, "Cash deposit");
    save(data);
    return MSG.DEPOSIT_SUCCESS;
  }

  function withdraw(number, amountText) {
    var err = validateAmount(amountText);
    if (err) return err;
    var amount = parseFloat(amountText);
    var data = load();
    var acc = data[number];
    if (!acc) return MSG.ACCOUNT_NOT_FOUND;
    if (!canTransact(acc.status)) return MSG.NOT_ALLOWED;
    if (amount > acc.balance) return MSG.INSUFFICIENT_FUNDS;
    acc.balance = round2(acc.balance - amount);
    addEntry(acc, "WITHDRAW", amount, "Cash withdrawal");
    save(data);
    return MSG.WITHDRAW_SUCCESS;
  }

  function transfer(fromNumber, targetText, amountText) {
    if (isBlank(targetText)) return MSG.TARGET_REQUIRED;
    var err = validateAmount(amountText);
    if (err) return err;
    var amount = parseFloat(amountText);
    var toNumber = String(targetText).trim();
    if (amount > TRANSFER_LIMIT) return MSG.LIMIT_EXCEEDED;
    if (fromNumber === toNumber) return MSG.SAME_ACCOUNT;
    var data = load();
    var from = data[fromNumber];
    if (!from) return MSG.ACCOUNT_NOT_FOUND;
    var to = data[toNumber];
    if (!to) return MSG.TARGET_NOT_FOUND;
    if (!canTransact(from.status)) return MSG.NOT_ALLOWED;
    if (!canTransact(to.status)) return MSG.TARGET_NOT_ALLOWED;
    if (amount > from.balance) return MSG.INSUFFICIENT_FUNDS;
    from.balance = round2(from.balance - amount);
    to.balance = round2(to.balance + amount);
    addEntry(from, "TRANSFER_OUT", amount, "Transfer to " + toNumber);
    addEntry(to, "TRANSFER_IN", amount, "Transfer from " + fromNumber);
    save(data);
    return MSG.TRANSFER_SUCCESS;
  }

  // ---- state transitions (same as AccountService) ----------------------

  function transition(number, requiredFrom, to, okMessage, actionName) {
    var data = load();
    var acc = data[number];
    if (!acc) return { ok: false, message: MSG.ACCOUNT_NOT_FOUND };
         var allowed = requiredFrom === "*"
           ? (acc.status === "Verified" || acc.status === "Suspended")
           : acc.status === requiredFrom;
    if (!allowed) {
      return { ok: false, message: "Illegal transition: " + actionName + " is not allowed from " + acc.status };
    }
    acc.status = to;
    save(data);
    return { ok: true, message: okMessage };
  }

  return {
    MSG: MSG,
    TRANSFER_LIMIT: TRANSFER_LIMIT,
    resetData: resetData,
    login: login,
    logout: logout,
    currentAccountNumber: currentAccountNumber,
    getAccount: getAccount,
    getAllAccounts: getAllAccounts,
    canTransact: canTransact,
    validateAmount: validateAmount,
    deposit: deposit,
    withdraw: withdraw,
    transfer: transfer,
    verify: function (n) { return transition(n, "Unverified", "Verified", "Account verified", "Verify"); },
    reportViolation: function (n) { return transition(n, "Verified", "Suspended", "Account suspended", "Violation"); },
    appeal: function (n) { return transition(n, "Suspended", "Verified", "Appeal approved", "Appeal"); },
    adminClose: function (n) { return transition(n, "*", "Closed", "Account closed", "AdminAction"); }
  };
})();

/* Shared helper: show a message in the page's #notification box. */
function showNotification(message, isSuccess) {
  var box = document.getElementById("notification");
  box.textContent = message;
  box.className = "notification " + (isSuccess ? "success" : "error");
  box.style.display = "block";
}

function formatMoney(n) {
  return Number(n).toFixed(2);
}
