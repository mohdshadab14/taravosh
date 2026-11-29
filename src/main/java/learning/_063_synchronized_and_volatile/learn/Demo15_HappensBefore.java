package learning._063_synchronized_and_volatile.learn;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * DEMO 15 - Happens-before: the rules that make plain fields visible.
 *
 * "A happens-before B" means: everything A did is visible to B, and A is ordered before B.
 * The Java Memory Model gives you these edges (among others):
 *   - Program order      : within ONE thread, earlier statements happen-before later ones.
 *   - Monitor lock       : unlock of a monitor happens-before every later lock of the SAME monitor.
 *   - Volatile           : write of a volatile happens-before every later read of that variable.
 *   - Thread.start()     : everything before start() happens-before the started thread's first action.
 *   - Thread.join()      : all actions of a thread happen-before join() returns in the joiner.
 *   - Executor/Future    : submitting a task happens-before it runs; task actions happen-before Future.get().
 *   - CountDownLatch etc.: countDown() happens-before the corresponding await() returns.
 *   - final fields       : correctly constructed objects publish their final fields safely.
 * All fields below are PLAIN (non-volatile) and the program is still correct, thanks to those edges.
 */
public class Demo15_HappensBefore {

    static int beforeStart;          // plain
    static int fromThread;           // plain
    static int fromTask;             // plain
    static int fromLatchWorker;      // plain

    static class ImmutablePoint {
        private final int x;         // final fields are safely published even through a data race
        private final int y;
        ImmutablePoint(int x, int y) { this.x = x; this.y = y; }
        int sum() { return x + y; }
    }

    public static void main(String[] args) throws Exception {
        ThreadUtil.section("start() and join()");
        beforeStart = 7;
        Thread t = new Thread(() -> {
            System.out.println("thread sees beforeStart = " + beforeStart + " (guaranteed 7: write before start())");
            fromThread = 99;
        });
        t.start();
        t.join();
        System.out.println("main sees fromThread = " + fromThread + " (guaranteed 99: write before join() returns)");

        ThreadUtil.section("ExecutorService: Future.get() orders the task's writes before the caller");
        ExecutorService pool = Executors.newSingleThreadExecutor();
        Future<?> f = pool.submit(() -> fromTask = 123);
        f.get();
        System.out.println("main sees fromTask = " + fromTask + " (guaranteed 123)");
        pool.shutdown();

        ThreadUtil.section("CountDownLatch: countDown() happens-before await() returns");
        CountDownLatch latch = new CountDownLatch(1);
        new Thread(() -> { fromLatchWorker = 555; latch.countDown(); }).start();
        latch.await();
        System.out.println("main sees fromLatchWorker = " + fromLatchWorker + " (guaranteed 555)");

        ThreadUtil.section("final fields: safe publication of an immutable object");
        ImmutablePoint[] shared = new ImmutablePoint[1];          // published through a plain array slot
        Thread publisher = new Thread(() -> shared[0] = new ImmutablePoint(3, 4));
        publisher.start();
        publisher.join();
        System.out.println("sum = " + shared[0].sum() + " (with final fields, a reader can never see x or y as 0)");
        System.out.println("\nWithout ANY happens-before edge between writer and reader, visibility is NOT guaranteed (Demo06).");
    }
}
