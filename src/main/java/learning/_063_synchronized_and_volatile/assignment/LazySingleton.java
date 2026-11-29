package learning._063_synchronized_and_volatile.assignment;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * ASSIGNMENT 5a - Lazy singleton with double-checked locking.
 * ------------------------------------------------------------
 * getInstance() must:
 *   - create the instance lazily (not at class-load time)
 *   - create EXACTLY ONE instance even when 32 threads call it at once
 *   - take the lock only while the instance has not been created yet (double-checked locking)
 *   - use a volatile field (explain in a comment: what could go wrong without volatile?)
 *
 * The constructor below is deliberately slow (20 ms) to expose races.
 *
 * Tests: Assignment05_SingletonsTest
 */
public class LazySingleton {

    private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

    // TODO: private static volatile LazySingleton instance;

    private LazySingleton() {
        CONSTRUCTIONS.incrementAndGet();
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static LazySingleton getInstance() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** Test hook: how many times was the constructor run? */
    public static int constructionCount() {
        return CONSTRUCTIONS.get();
    }
}
