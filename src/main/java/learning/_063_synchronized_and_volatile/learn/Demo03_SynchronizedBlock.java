package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 3 - synchronized blocks and lock objects.
 *
 * Why blocks instead of methods?
 *   1. Smaller critical section: do slow work OUTSIDE the lock, only the shared update INSIDE.
 *   2. Choose the lock: a private lock object cannot be locked by outside code.
 *   3. Several independent locks (fine-grained locking) = more parallelism.
 *
 * Choosing a lock object - GOOD: private final Object lock = new Object();
 * BAD: 'this' (outside code can lock it too), a String literal (interned, shared JVM-wide),
 *      a boxed Integer/Long (cached, shared), a non-final field (the lock can change under you),
 *      Class objects of shared classes (unrelated code may lock them).
 */
public class Demo03_SynchronizedBlock {

    /** Slow work outside the lock, only the tiny update inside. */
    static class Accumulator {
        private final Object lock = new Object();
        private long total;

        void addSquare(int n) {
            long square = (long) n * n;          // computed WITHOUT the lock (no shared state)
            synchronized (lock) {                // critical section is as small as possible
                total += square;
            }
        }

        long getTotal() {
            synchronized (lock) {
                return total;
            }
        }
    }

    /** Two independent pieces of state -> two locks -> hits and misses never block each other. */
    static class CacheStats {
        private final Object hitsLock = new Object();
        private final Object missesLock = new Object();
        private int hits;
        private int misses;

        void hit()  { synchronized (hitsLock)   { hits++; } }
        void miss() { synchronized (missesLock) { misses++; } }

        int hits()   { synchronized (hitsLock)   { return hits; } }
        int misses() { synchronized (missesLock) { return misses; } }
    }

    public static void main(String[] args) {
        ThreadUtil.section("Small critical section with a private lock");
        Accumulator acc = new Accumulator();
        ThreadUtil.runInParallel(4, () -> {
            for (int i = 1; i <= 1_000; i++) acc.addSquare(i);
        });
        long oneThread = 0;
        for (int i = 1; i <= 1_000; i++) oneThread += (long) i * i;
        System.out.printf("expected=%,d actual=%,d%n", oneThread * 4, acc.getTotal());

        ThreadUtil.section("Fine-grained locking: separate locks for separate state");
        CacheStats stats = new CacheStats();
        ThreadUtil.runInParallel(4, () -> {
            for (int i = 0; i < 100_000; i++) {
                stats.hit();
                if (i % 2 == 0) stats.miss();
            }
        });
        System.out.printf("hits: expected=%,d actual=%,d%n", 4 * 100_000, stats.hits());
        System.out.printf("misses: expected=%,d actual=%,d%n", 4 * 50_000, stats.misses());

        ThreadUtil.section("Never lock on these");
        System.out.println("synchronized(\"lock\")      -> same interned String everywhere in the JVM");
        System.out.println("synchronized(Integer.valueOf(1)) -> cached instance shared by unrelated code");
        System.out.println("synchronized(this) on a public class -> callers can interfere by locking your object");
    }
}
