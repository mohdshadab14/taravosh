package learning._063_synchronized_and_volatile.learn;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * DEMO 9 - What volatile IS good for: safe hand-off, ordering and immutable snapshots.
 *
 * Part 1 - Ordering ("piggybacking"): everything the writer did BEFORE a volatile write is visible
 *          to a reader that sees that write. A plain field becomes safe to read after the volatile flag.
 * Part 2 - Volatile reference to an IMMUTABLE object: readers always see a consistent snapshot.
 * Part 3 - Two separate volatile fields are NOT one atomic unit: readers can see "half an update".
 */
public class Demo09_VolatilePublication {

    // ---------- Part 1 ----------
    static class Handoff {
        int data;                         // plain field
        volatile boolean ready;           // volatile flag

        void write() {
            data = 42;                    // (1) ordinary write
            ready = true;                 // (2) volatile write: publishes (1) too
        }

        int read() {
            while (!ready) {              // volatile read
                Thread.onSpinWait();
            }
            return data;                  // guaranteed to see 42 (happens-before)
        }
    }

    // ---------- Part 2: immutable snapshot ----------
    record Config(String name, int port) { }          // records are immutable

    static class ConfigHolder {
        volatile Config current = new Config("alpha", 1);
    }

    // ---------- Part 3: two volatile fields ----------
    static class TornConfig {
        volatile String name = "alpha";
        volatile int port = 1;
    }

    public static void main(String[] args) throws InterruptedException {
        ThreadUtil.section("Part 1: volatile flag publishes the data written before it");
        final int rounds = 2_000;
        AtomicInteger correct = new AtomicInteger();
        for (int i = 0; i < rounds; i++) {
            Handoff h = new Handoff();
            Thread reader = new Thread(() -> { if (h.read() == 42) correct.incrementAndGet(); });
            reader.start();
            h.write();
            reader.join();
        }
        System.out.printf("reader saw data=42 in %d of %d rounds (guaranteed: all)%n", correct.get(), rounds);

        ThreadUtil.section("Part 2: volatile reference to an immutable object = consistent snapshots");
        ConfigHolder holder = new ConfigHolder();
        AtomicInteger inconsistent = new AtomicInteger();
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                holder.current = (i % 2 == 0) ? new Config("beta", 2) : new Config("alpha", 1);
            }
        });
        Thread reader = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                Config c = holder.current;                 // ONE volatile read = whole consistent object
                boolean consistent = (c.name().equals("alpha") && c.port() == 1)
                        || (c.name().equals("beta") && c.port() == 2);
                if (!consistent) inconsistent.incrementAndGet();
            }
        });
        writer.start(); reader.start(); writer.join(); reader.join();
        System.out.println("inconsistent snapshots seen: " + inconsistent.get() + "  (expected: 0)");

        ThreadUtil.section("Part 3: two volatile fields are NOT updated atomically");
        TornConfig torn = new TornConfig();
        AtomicInteger tornReads = new AtomicInteger();
        Thread writer2 = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                if (i % 2 == 0) { torn.name = "beta";  Thread.yield(); torn.port = 2; }
                else            { torn.name = "alpha"; Thread.yield(); torn.port = 1; }
            }
        });
        Thread reader2 = new Thread(() -> {
            for (int i = 0; i < 200_000; i++) {
                String n = torn.name;
                int p = torn.port;
                boolean consistent = (n.equals("alpha") && p == 1) || (n.equals("beta") && p == 2);
                if (!consistent) tornReads.incrementAndGet();
            }
        });
        writer2.start(); reader2.start(); writer2.join(); reader2.join();
        System.out.println("torn (name/port mismatched) reads seen: " + tornReads.get()
                + "  (expected: > 0 - each field is visible, but the PAIR is not atomic)");
    }
}
