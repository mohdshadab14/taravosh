package learning._063_synchronized_and_volatile.learn;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * DEMO 8 - volatile gives VISIBILITY and ORDERING, but NOT ATOMICITY.
 *
 * count++ on a volatile int is still read -> add -> write. Two threads can interleave between the
 * read and the write, so updates are lost exactly like in Demo01. Visibility alone is not enough
 * for compound actions (read-modify-write, check-then-act).
 *
 * Fixes: synchronized, AtomicInteger (CAS), LongAdder, or a Lock.
 */
public class Demo08_VolatileNotAtomic {

    static volatile int volatileCount;
    static volatile int volatileWidened;

    static int syncCount;
    static synchronized void syncIncrement() { syncCount++; }

    public static void main(String[] args) {
        final int threads = 4;
        final int perThread = 500_000;
        final int expected = threads * perThread;
        AtomicInteger atomic = new AtomicInteger();

        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) volatileCount++;      // NOT atomic
        });
        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) syncIncrement();      // atomic via lock
        });
        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) atomic.incrementAndGet(); // atomic via CAS
        });

        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < 20_000; i++) {                       // widened read-modify-write
                int tmp = volatileWidened;
                Thread.yield();
                volatileWidened = tmp + 1;
            }
        });

        ThreadUtil.section("Results (expected " + String.format("%,d", expected) + ")");
        System.out.printf("volatile int ++        : %,d   <- may lose updates on multi-core machines%n", volatileCount);
        System.out.printf("volatile, widened (x20k): %,d of %,d   <- lost updates on ANY machine%n",
                volatileWidened, threads * 20_000);
        System.out.printf("synchronized method    : %,d%n", syncCount);
        System.out.printf("AtomicInteger          : %,d%n", atomic.get());
    }
}
