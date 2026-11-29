package learning._225_pattern_singleton.learn;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

/**
 * Lazy without a lock: check-then-act. Two threads can both see null and both construct.
 * The latches hold every thread inside the null check so the extra instances show every run.
 */
public class Demo02_LazyNotThreadSafe {

    static final class BrokenCache {
        private static BrokenCache instance;
        private static int constructions;

        private BrokenCache() {
            constructions++;
        }

        static BrokenCache getInstance(CountDownLatch ready, CountDownLatch start) throws InterruptedException {
            if (instance == null) {          // CHECK
                ready.countDown();
                start.await();               // everyone who saw null waits here
                instance = new BrokenCache(); // ACT — each waiter constructs
            }
            return instance;
        }

        static int constructions() {
            return constructions;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        int threads = 8;
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        Set<BrokenCache> seen = ConcurrentHashMap.newKeySet();
        List<Thread> workers = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            Thread worker = new Thread(() -> {
                try {
                    seen.add(BrokenCache.getInstance(ready, start));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            workers.add(worker);
            worker.start();
        }

        ready.await();          // all 8 are inside the null check
        start.countDown();      // release them together
        for (Thread worker : workers) {
            worker.join();
        }

        System.out.println("threads             : " + threads);
        System.out.println("distinct instances  : " + seen.size());
        System.out.println("constructor calls   : " + BrokenCache.constructions());
        System.out.println("-> expect 8 and 8. A singleton must be 1 and 1.");
    }
}
