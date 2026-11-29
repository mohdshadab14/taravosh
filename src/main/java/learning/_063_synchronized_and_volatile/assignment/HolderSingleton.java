package learning._063_synchronized_and_volatile.assignment;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * ASSIGNMENT 5b - Lazy singleton with the initialization-on-demand holder idiom.
 * ------------------------------------------------------------
 * No synchronized, no volatile: use a private static nested class 'Holder' with a static final INSTANCE.
 * The JVM guarantees class initialization is thread-safe and happens only when Holder is first used.
 *
 * Tests: Assignment05_SingletonsTest
 */
public class HolderSingleton {

    private static final AtomicInteger CONSTRUCTIONS = new AtomicInteger();

    private HolderSingleton() {
        CONSTRUCTIONS.incrementAndGet();
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // TODO: private static class Holder { static final HolderSingleton INSTANCE = new HolderSingleton(); }

    public static HolderSingleton getInstance() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public static int constructionCount() {
        return CONSTRUCTIONS.get();
    }
}
