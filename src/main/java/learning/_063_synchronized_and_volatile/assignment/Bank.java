package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 2b - Deadlock-free money transfer.
 * ------------------------------------------------------------
 * transfer(from, to, amount) must move money ATOMICALLY: no other thread may ever observe the money
 * missing from both accounts (or present in both), and the total must be conserved.
 *
 * Naive solution:   synchronized (from) { synchronized (to) { ... } }
 * -> DEADLOCK when thread 1 runs transfer(a, b) while thread 2 runs transfer(b, a).
 *
 * Your solution: always acquire the two locks in a GLOBAL ORDER (lower Account id first),
 * regardless of the direction of the transfer. Then:
 *   if (!from.tryWithdraw(amount)) return false;  to.deposit(amount);  return true;
 * inside both locks (the locks are reentrant, so Account's own synchronized methods are fine).
 *
 * Rules:
 *  - from == to (same id)            -> IllegalArgumentException
 *  - amount <= 0                     -> IllegalArgumentException
 *  - insufficient funds              -> return false, nothing changes
 *
 * The test holds the lower-id account's lock from the outside and checks that your code does not hold
 * the HIGHER-id account's lock while it waits.
 *
 * Tests: Assignment02_BankTest
 */
public class Bank {

    public boolean transfer(Account from, Account to, long amount) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
