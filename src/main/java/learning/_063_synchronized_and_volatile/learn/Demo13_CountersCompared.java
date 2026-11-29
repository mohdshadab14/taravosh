package learning._063_synchronized_and_volatile.learn;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;

/**
 * DEMO 13 - Five ways to count, compared (correctness and rough speed).
 *
 *   synchronized   : intrinsic lock, simple, auto-release, no timeout/tryLock.
 *   ReentrantLock  : explicit lock/unlock (ALWAYS in finally), tryLock, timeouts, fairness, Conditions.
 *   AtomicInteger  : lock-free compare-and-swap (CAS); great for a single variable.
 *   LongAdder      : striped cells, fastest under HEAVY contention for counters; sum() is not a snapshot.
 *   volatile ++    : WRONG (not atomic) - included to show the lost updates.
 *
 * Timings depend on the machine and JIT warm-up; compare the ORDER OF MAGNITUDE, not exact numbers.
 */
public class Demo13_CountersCompared {

    static int syncCount;
    static synchronized void syncIncrement() { syncCount++; }

    static int lockCount;
    static final ReentrantLock LOCK = new ReentrantLock();

    static volatile int volatileCount;

    public static void main(String[] args) {
        final int threads = 4;
        final int perThread = 1_000_000;
        final int expected = threads * perThread;
        AtomicInteger atomic = new AtomicInteger();
        LongAdder adder = new LongAdder();

        // warm-up so the JIT has compiled the loops before we time them
        ThreadUtil.runInParallel(threads, () -> { for (int i = 0; i < 50_000; i++) { atomic.incrementAndGet(); adder.increment(); } });
        atomic.set(0);
        adder.reset();

        long tSync = ThreadUtil.timeMillis(() -> ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) syncIncrement();
        }));
        long tLock = ThreadUtil.timeMillis(() -> ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) {
                LOCK.lock();
                try {
                    lockCount++;
                } finally {
                    LOCK.unlock();                      // ALWAYS unlock in finally
                }
            }
        }));
        long tAtomic = ThreadUtil.timeMillis(() -> ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) atomic.incrementAndGet();
        }));
        long tAdder = ThreadUtil.timeMillis(() -> ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) adder.increment();
        }));
        long tVolatile = ThreadUtil.timeMillis(() -> ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < perThread; i++) volatileCount++;
        }));

        ThreadUtil.section("Expected total = " + String.format("%,d", expected));
        System.out.printf("%-16s %,12d  %5d ms%n", "synchronized", syncCount, tSync);
        System.out.printf("%-16s %,12d  %5d ms%n", "ReentrantLock", lockCount, tLock);
        System.out.printf("%-16s %,12d  %5d ms%n", "AtomicInteger", atomic.get(), tAtomic);
        System.out.printf("%-16s %,12d  %5d ms%n", "LongAdder", adder.sum(), tAdder);
        System.out.printf("%-16s %,12d  %5d ms   <- WRONG when lower than expected%n", "volatile ++", volatileCount, tVolatile);
    }
}
