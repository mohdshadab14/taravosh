package _063_synchronized_and_volatile.assignments;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;

/** Helpers for the assignment tests: start N threads together and re-throw any worker failure in the test thread. */
final class ConcurrencyTestSupport {

    private ConcurrencyTestSupport() { }

    static void runInParallel(int threads, Runnable task) throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        List<Throwable> failures = new CopyOnWriteArrayList<>();
        for (int i = 0; i < threads; i++) {
            Thread t = new Thread(() -> {
                ready.countDown();
                try {
                    go.await();
                    task.run();
                } catch (Throwable e) {
                    failures.add(e);
                } finally {
                    done.countDown();
                }
            }, "test-worker-" + i);
            t.setDaemon(true);
            t.start();
        }
        ready.await();
        go.countDown();
        done.await();
        if (!failures.isEmpty()) {
            throw new AssertionError("a worker thread failed: " + failures.get(0), failures.get(0));
        }
    }

    /** Starts a daemon thread running the task. */
    static Thread startThread(Runnable task) {
        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
        return t;
    }
}
