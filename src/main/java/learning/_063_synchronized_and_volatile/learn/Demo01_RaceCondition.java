package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 1 - Race condition: why count++ is NOT thread-safe.
 *
 * count++ is three steps: READ count -> ADD 1 -> WRITE count.
 * Two threads can both READ 5, both WRITE 6: one increment is lost (a "lost update").
 * This is a compound read-modify-write, so it needs ATOMICITY.
 *
 * Run it several times: on a multi-core machine the total is usually LESS than expected and differs
 * on every run. On a single core (or when the JIT/scheduler happens to be kind) the plain version
 * can print lost=0 - the bug is still there, just not triggered. Part 2 widens the window between
 * READ and WRITE with Thread.yield() so the race shows up on ANY machine.
 */
public class Demo01_RaceCondition {

    static class UnsafeCounter {
        private int count;                       // shared mutable state, no protection

        void increment() { count++; }

        /** Same logic as count++, but with the read and the write pulled apart. */
        void incrementWidened() {
            int tmp = count;                     // READ
            Thread.yield();                      // give other threads a chance to run right here
            count = tmp + 1;                     // WRITE (possibly overwriting someone else's update)
        }

        int get() { return count; }
    }

    public static void main(String[] args) {
        final int threads = 4;
        final int perThread = 500_000;
        final int expected = threads * perThread;

        System.out.println("CPU cores available: " + Runtime.getRuntime().availableProcessors());

        ThreadUtil.section("Part 1: plain count++ (4 threads x 500,000 increments)");
        for (int round = 1; round <= 3; round++) {
            UnsafeCounter counter = new UnsafeCounter();
            ThreadUtil.runInParallel(threads, () -> {
                for (int i = 0; i < perThread; i++) counter.increment();
            });
            System.out.printf("round %d: expected=%,d actual=%,d lost=%,d%n",
                    round, expected, counter.get(), expected - counter.get());
        }
        System.out.println("-> lost > 0 means increments were overwritten by other threads.");

        ThreadUtil.section("Part 2: widened window (4 threads x 20,000 increments)");
        UnsafeCounter widened = new UnsafeCounter();
        ThreadUtil.runInParallel(threads, () -> {
            for (int i = 0; i < 20_000; i++) widened.incrementWidened();
        });
        System.out.printf("expected=%,d actual=%,d lost=%,d%n",
                threads * 20_000, widened.get(), threads * 20_000 - widened.get());
    }
}
