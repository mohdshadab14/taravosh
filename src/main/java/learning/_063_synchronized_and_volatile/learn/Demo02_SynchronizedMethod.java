package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 2 - synchronized methods.
 *
 * - A synchronized INSTANCE method locks on 'this'  (the object's intrinsic lock / monitor).
 * - A synchronized STATIC method locks on the Class object (SafeCounter.class).
 * - Only ONE thread at a time can hold a given lock -> mutual exclusion (atomicity).
 * - Releasing a lock happens-before the next acquisition of the same lock -> VISIBILITY.
 * - The lock is released automatically, even if the method throws.
 */
public class Demo02_SynchronizedMethod {

    static class SafeCounter {
        private int count;
        private static int totalCreated;          // static state needs a static (class-level) lock

        synchronized void increment() { count++; }

        synchronized int get() { return count; } // reads must be synchronized too (visibility!)

        // Exactly equivalent to the synchronized method above:
        void incrementVerbose() {
            synchronized (this) {
                count++;
            }
        }

        static synchronized void registerCreation() { totalCreated++; }   // locks SafeCounter.class

        static synchronized int getTotalCreated() { return totalCreated; }
    }

    public static void main(String[] args) {
        final int threads = 4;
        final int perThread = 500_000;

        ThreadUtil.section("synchronized instance method");
        SafeCounter counter = new SafeCounter();
        long ms = ThreadUtil.timeMillis(() -> ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) counter.increment();
        }));
        System.out.printf("expected=%,d actual=%,d  (%d ms)%n", threads * perThread, counter.get(), ms);

        ThreadUtil.section("synchronized static method (class lock)");
        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < 100_000; i++) SafeCounter.registerCreation();
        });
        System.out.printf("expected=%,d actual=%,d%n", threads * 100_000, SafeCounter.getTotalCreated());

        ThreadUtil.section("synchronized(this) block == synchronized method");
        SafeCounter verbose = new SafeCounter();
        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) verbose.incrementVerbose();
        });
        System.out.printf("expected=%,d actual=%,d%n", threads * perThread, verbose.get());
    }
}
