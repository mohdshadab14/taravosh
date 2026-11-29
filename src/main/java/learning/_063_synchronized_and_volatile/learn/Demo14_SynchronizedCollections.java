package learning._063_synchronized_and_volatile.learn;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DEMO 14 - A thread-safe collection does not make YOUR compound actions thread-safe.
 *
 *  Part 1: Collections.synchronizedList makes each call atomic, but iteration is many calls:
 *          you must lock the list yourself while iterating (or use CopyOnWriteArrayList).
 *  Part 2: check-then-act ("if absent, create") on a synchronizedMap is still a race.
 *          Fix: hold the lock for the whole compound action, or use ConcurrentHashMap.computeIfAbsent.
 */
public class Demo14_SynchronizedCollections {

    public static void main(String[] args) throws InterruptedException {
        ThreadUtil.section("Part 1: iterating a synchronizedList while another thread modifies it");
        List<Integer> list = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < 1_000; i++) list.add(i);

        Thread writer = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                list.add(i);
                if (list.size() > 2_000) list.remove(0);
                if (i % 100 == 0) Thread.yield();
            }
        });
        writer.start();
        int cme = 0;
        for (int round = 0; round < 300; round++) {
            try {
                long sum = 0;
                for (int x : list) sum += x;                     // NOT atomic as a whole
            } catch (ConcurrentModificationException e) {
                cme++;
            }
        }
        writer.join();
        System.out.println("ConcurrentModificationException in " + cme + " of 300 unprotected iterations (expected: > 0)");

        int cmeLocked = 0;
        Thread writer2 = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) { list.add(i); if (list.size() > 2_000) list.remove(0); if (i % 100 == 0) Thread.yield(); }
        });
        writer2.start();
        for (int round = 0; round < 300; round++) {
            try {
                synchronized (list) {                            // FIX: lock the list during iteration
                    long sum = 0;
                    for (int x : list) sum += x;
                }
            } catch (ConcurrentModificationException e) {
                cmeLocked++;
            }
        }
        writer2.join();
        System.out.println("with synchronized(list) around the loop: " + cmeLocked + " exceptions (expected: 0)");

        ThreadUtil.section("Part 2: check-then-act on a synchronized map");
        Map<String, String> syncMap = Collections.synchronizedMap(new HashMap<>());
        AtomicInteger createdUnsafe = new AtomicInteger();
        ThreadUtil.runInParallel(8, () -> {
            if (!syncMap.containsKey("key")) {                   // CHECK (atomic by itself)
                createdUnsafe.incrementAndGet();                 // expensive creation happens here
                ThreadUtil.sleep(20);
                syncMap.put("key", "value");                     // ACT (atomic by itself) - but not together!
            }
        });
        System.out.println("synchronizedMap, check-then-act : value created " + createdUnsafe.get()
                + " times (expected: 1, usually more)");

        Map<String, String> syncMap2 = Collections.synchronizedMap(new HashMap<>());
        AtomicInteger createdLocked = new AtomicInteger();
        ThreadUtil.runInParallel(8, () -> {
            synchronized (syncMap2) {                            // FIX 1: one lock around the compound action
                if (!syncMap2.containsKey("key")) {
                    createdLocked.incrementAndGet();
                    ThreadUtil.sleep(20);
                    syncMap2.put("key", "value");
                }
            }
        });
        System.out.println("with synchronized(map) block     : value created " + createdLocked.get() + " time(s)");

        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        AtomicInteger createdChm = new AtomicInteger();
        ThreadUtil.runInParallel(8, () -> chm.computeIfAbsent("key", k -> {   // FIX 2: atomic compound operation
            createdChm.incrementAndGet();
            ThreadUtil.sleep(20);
            return "value";
        }));
        System.out.println("ConcurrentHashMap.computeIfAbsent : value created " + createdChm.get() + " time(s)");
    }
}
