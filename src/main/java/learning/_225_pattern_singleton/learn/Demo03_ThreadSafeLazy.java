package learning._225_pattern_singleton.learn;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Three lazy forms that stay at one instance under threads.
 * Prefer the holder. Write double-checked locking only when you can keep the volatile.
 */
public class Demo03_ThreadSafeLazy {

    /** Correct, but the lock is taken on every call, including after creation. */
    static final class SynchronizedCache {
        private static SynchronizedCache instance;

        private SynchronizedCache() {}

        static synchronized SynchronizedCache getInstance() {
            if (instance == null) {
                instance = new SynchronizedCache();
            }
            return instance;
        }
    }

    /**
     * Lock only while creating. volatile stops a reader from seeing a half-constructed object
     * and stops a stale cached null.
     */
    static final class DoubleCheckedCache {
        private static volatile DoubleCheckedCache instance;

        private DoubleCheckedCache() {}

        static DoubleCheckedCache getInstance() {
            DoubleCheckedCache local = instance;
            if (local == null) {
                synchronized (DoubleCheckedCache.class) {
                    local = instance;
                    if (local == null) {
                        instance = local = new DoubleCheckedCache();
                    }
                }
            }
            return local;
        }
    }

    /** The nested class is initialized on first use, exactly once, by the JVM. */
    static final class HolderCache {
        private HolderCache() {}

        private static final class Holder {
            static final HolderCache INSTANCE = new HolderCache();
        }

        static HolderCache getInstance() {
            return Holder.INSTANCE;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        check("synchronized method", SynchronizedCache::getInstance);
        check("double-checked", DoubleCheckedCache::getInstance);
        check("holder idiom", HolderCache::getInstance);
        System.out.println("-> expect distinct=1 for each.");
    }

    private static void check(String name, Supplier<Object> getter) throws InterruptedException {
        int threads = 8;
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    seen.add(getter.get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        ready.await();
        start.countDown();
        pool.shutdown();
        if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException(name + " did not finish");
        }
        System.out.printf("%-22s distinct=%d%n", name, seen.size());
    }
}
