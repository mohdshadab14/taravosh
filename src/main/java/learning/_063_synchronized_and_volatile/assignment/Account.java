package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 2a - Thread-safe bank account.
 * ------------------------------------------------------------
 * Every method must be thread-safe and must lock on the Account object itself
 * (use synchronized methods) - Bank.transfer relies on that.
 *
 *  - deposit(amount):  amount must be > 0, else IllegalArgumentException
 *  - tryWithdraw(amount): amount must be > 0 (IllegalArgumentException);
 *        returns true and subtracts if balance >= amount, otherwise returns false and changes nothing
 *  - getBalance()
 *
 * Tests: Assignment02_BankTest
 */
public class Account {

    private final int id;          // unique id, used by Bank for lock ordering
    private long balance;

    public Account(int id, long openingBalance) {
        if (openingBalance < 0) throw new IllegalArgumentException("negative opening balance");
        this.id = id;
        this.balance = openingBalance;
    }

    public int getId() {
        return id;
    }

    public void deposit(long amount) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public boolean tryWithdraw(long amount) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public long getBalance() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
