package bank;

/**
 * The same five demo accounts that the GUI pages use (gui/js/bank.js),
 * so Java tests and Selenium tests can start from identical data.
 */
public final class SampleData {

    private SampleData() {
    }

    public static AccountRepository createRepository() {
        AccountRepository repo = new InMemoryAccountRepository();
        repo.save(new ClientAccount("1001", "Ahmed Hassan", "pass1001", 1000.00, AccountStatus.VERIFIED));
        repo.save(new ClientAccount("1002", "Mona Adel", "pass1002", 500.00, AccountStatus.SUSPENDED));
        repo.save(new ClientAccount("1003", "Omar Khaled", "pass1003", 0.00, AccountStatus.CLOSED));
        repo.save(new ClientAccount("1004", "Sara Ali", "pass1004", 200.00, AccountStatus.UNVERIFIED));
        repo.save(new ClientAccount("1005", "Youssef Samir", "pass1005", 7000.00, AccountStatus.VERIFIED));
        return repo;
    }

    /** Convenience: a controller wired to a fresh copy of the demo data. */
    public static ClientController createController() {
        AccountService service = new AccountService(createRepository());
        return new ClientController(service, new TransactionProcessor(service));
    }
}
