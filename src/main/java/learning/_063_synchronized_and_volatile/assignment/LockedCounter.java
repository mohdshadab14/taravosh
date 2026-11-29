package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 1b - Thread-safe counter with a PRIVATE LOCK OBJECT (synchronized blocks).
 * ------------------------------------------------------------
 * Same behaviour as SafeCounter, but do NOT use synchronized methods and do NOT lock on 'this'.
 * Declare 'private final Object lock = new Object();' and use synchronized (lock) { ... }.
 *
 * Why? Outside code can synchronize on your object and block you (or deadlock with you).
 * The test holds this counter's monitor and expects increment() to still work.
 *
 * Tests: Assignment01_CountersTest
 */
public class LockedCounter {

    private int count;
    // TODO: private final Object lock = new Object();

    public void increment() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void decrement() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public int addAndGet(int delta) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public int get() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
