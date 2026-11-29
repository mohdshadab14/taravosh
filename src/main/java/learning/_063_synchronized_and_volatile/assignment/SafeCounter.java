package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 1a - Thread-safe counter with synchronized METHODS.
 * ------------------------------------------------------------
 * Make this class thread-safe by using synchronized instance methods.
 *  - increment() / decrement(): atomic read-modify-write
 *  - get(): must also be synchronized (visibility!)
 *  - addAndGet(delta): add delta and return the NEW value, atomically
 *
 * The lock MUST be the counter object itself (that is what a synchronized method uses);
 * the test holds the counter's monitor and expects increment() to block.
 *
 * Tests: Assignment01_CountersTest
 */
public class SafeCounter {

    private int count;   // shared mutable state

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
