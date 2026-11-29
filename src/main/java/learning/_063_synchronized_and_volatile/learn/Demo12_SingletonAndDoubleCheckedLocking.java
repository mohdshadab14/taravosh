package learning._063_synchronized_and_volatile.learn;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DEMO 12 - Lazy singletons: where synchronized AND volatile work together.
 *
 *  1. BrokenSingleton        - check-then-act without synchronization: several instances can be created.
 *  2. SynchronizedSingleton  - correct but takes the lock on EVERY call.
 *  3. DoubleCheckedSingleton - lock only while creating. The field MUST be volatile:
 *        'instance = new X()' is really (a) allocate, (b) run constructor, (c) assign reference.
 *        Without volatile, (c) may be reordered before (b): another thread can see a non-null
 *        reference to a HALF-CONSTRUCTED object.
 *  4. Holder idiom           - lazy + thread-safe thanks to class-loading guarantees, no explicit locking.
 *  5. Enum singleton         - simplest, serialization-safe (Effective Java).
 */
public class Demo12_SingletonAndDoubleCheckedLocking {

    static final AtomicInteger BROKEN = new AtomicInteger();
    static final AtomicInteger SYNC = new AtomicInteger();
    static final AtomicInteger DCL = new AtomicInteger();
    static final AtomicInteger HOLDER = new AtomicInteger();

    static class BrokenSingleton {
        private static BrokenSingleton instance;
        private BrokenSingleton() { BROKEN.incrementAndGet(); ThreadUtil.sleep(50); }  // slow ctor widens the race

        static BrokenSingleton getInstance() {
            if (instance == null) {                  // CHECK
                instance = new BrokenSingleton();    // ACT  (another thread may also pass the check)
            }
            return instance;
        }
    }

    static class SynchronizedSingleton {
        private static SynchronizedSingleton instance;
        private SynchronizedSingleton() { SYNC.incrementAndGet(); ThreadUtil.sleep(50); }

        static synchronized SynchronizedSingleton getInstance() {      // lock on every call
            if (instance == null) instance = new SynchronizedSingleton();
            return instance;
        }
    }

    static class DoubleCheckedSingleton {
        private static volatile DoubleCheckedSingleton instance;       // volatile is REQUIRED
        private DoubleCheckedSingleton() { DCL.incrementAndGet(); ThreadUtil.sleep(50); }

        static DoubleCheckedSingleton getInstance() {
            DoubleCheckedSingleton local = instance;                   // one volatile read in the fast path
            if (local == null) {                                       // 1st check, no lock
                synchronized (DoubleCheckedSingleton.class) {
                    local = instance;
                    if (local == null) {                               // 2nd check, with lock
                        instance = local = new DoubleCheckedSingleton();
                    }
                }
            }
            return local;
        }
    }

    static class HolderSingleton {
        private HolderSingleton() { HOLDER.incrementAndGet(); ThreadUtil.sleep(50); }

        private static class Holder {                                   // loaded on first use of Holder
            static final HolderSingleton INSTANCE = new HolderSingleton();
        }

        static HolderSingleton getInstance() { return Holder.INSTANCE; }
    }

    enum EnumSingleton { INSTANCE; void hello() { } }

    private static void check(String name, AtomicInteger constructions, java.util.function.Supplier<Object> getter) {
        Set<Object> distinct = Collections.newSetFromMap(new ConcurrentHashMap<>());
        ThreadUtil.runInParallel(16, () -> distinct.add(getter.get()));
        System.out.printf("%-26s distinct instances=%d  constructor calls=%d%n",
                name, distinct.size(), constructions.get());
    }

    public static void main(String[] args) {
        ThreadUtil.section("16 threads call getInstance() at the same time (expect 1 instance)");
        check("BrokenSingleton", BROKEN, BrokenSingleton::getInstance);
        check("SynchronizedSingleton", SYNC, SynchronizedSingleton::getInstance);
        check("DoubleCheckedSingleton", DCL, DoubleCheckedSingleton::getInstance);
        check("HolderSingleton", HOLDER, HolderSingleton::getInstance);
        System.out.println("EnumSingleton              always exactly one: " + (EnumSingleton.INSTANCE == EnumSingleton.valueOf("INSTANCE")));
        System.out.println("-> BrokenSingleton usually shows > 1 instance. The others always show 1.");
    }
}
