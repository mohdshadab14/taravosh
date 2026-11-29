package learning._063_synchronized_and_volatile.learn;

import java.util.concurrent.CountDownLatch;

/**
 * Small helpers shared by the demos.
 *
 * NOTE: CountDownLatch.countDown() happens-before the matching await() returns, so after
 * runInParallel() returns, the calling thread is guaranteed to see everything the workers wrote.
 * That is why the demos can safely read "unsafe" fields at the end (see Demo15).
 */
public final class ThreadUtil {

    private ThreadUtil() { }

    /** Starts {@code threads} threads that all begin {@code task} at (nearly) the same moment and waits for all. */
    public static void runInParallel(int threads, Runnable task) {
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                ready.countDown();
                try {
                    go.await();                 // wait for the starting gun: maximises contention
                    task.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }, "worker-" + i);
            t.start();
        }
        try {
            ready.await();
            go.countDown();
            done.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Runs the task and returns the elapsed time in milliseconds. */
    public static long timeMillis(Runnable task) {
        long start = System.nanoTime();
        task.run();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
