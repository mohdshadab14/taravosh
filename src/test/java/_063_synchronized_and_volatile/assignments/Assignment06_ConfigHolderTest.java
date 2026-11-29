package _063_synchronized_and_volatile.assignments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import learning._063_synchronized_and_volatile.assignment.ConfigHolder;
import learning._063_synchronized_and_volatile.assignment.Settings;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for Assignment 6: ConfigHolder (volatile immutable snapshot + synchronized writers). */
class Assignment06_ConfigHolderTest {

    @Test
    @DisplayName("replace() and current()/version()")
    void basics() {
        ConfigHolder h = new ConfigHolder(new Settings("alpha", 1));
        assertEquals(new Settings("alpha", 1), h.current());
        assertEquals(0, h.version());
        h.replace(new Settings("beta", 2));
        assertEquals(new Settings("beta", 2), h.current());
        assertEquals(1, h.version());
        h.update(s -> new Settings(s.host(), s.port() + 10));
        assertEquals(new Settings("beta", 12), h.current());
        assertEquals(2, h.version());
    }

    @Test
    @DisplayName("update(): 4 threads x 10,000 updates lose nothing")
    void concurrentUpdatesAreAtomic() {
        ConfigHolder h = new ConfigHolder(new Settings("host", 0));
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(4, () -> {
                    for (int i = 0; i < 10_000; i++) h.update(s -> new Settings(s.host(), s.port() + 1));
                }));
        assertEquals(40_000, h.current().port());
        assertEquals(40_000, h.version());
    }

    @Test
    @DisplayName("readers always see a consistent (host, port) pair while a writer swaps snapshots")
    void readersSeeConsistentSnapshots() throws Exception {
        ConfigHolder h = new ConfigHolder(new Settings("alpha", 1));
        AtomicBoolean stop = new AtomicBoolean();
        AtomicInteger inconsistent = new AtomicInteger();
        Thread writer = ConcurrencyTestSupport.startThread(() -> {
            int i = 0;
            while (!stop.get()) {
                h.replace((i++ % 2 == 0) ? new Settings("beta", 2) : new Settings("alpha", 1));
            }
        });
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(4, () -> {
                    for (int i = 0; i < 100_000; i++) {
                        Settings s = h.current();
                        boolean ok = (s.host().equals("alpha") && s.port() == 1)
                                || (s.host().equals("beta") && s.port() == 2);
                        if (!ok) inconsistent.incrementAndGet();
                    }
                }));
        stop.set(true);
        writer.join(2_000);
        assertEquals(0, inconsistent.get());
    }

    @Test
    @DisplayName("readers do not need a lock: current() works while a writer's monitor is held (structure check)")
    void readersAreLockFree() throws Exception {
        ConfigHolder h = new ConfigHolder(new Settings("alpha", 1));
        AtomicBoolean read = new AtomicBoolean();
        Thread t;
        synchronized (h) {                                    // writers lock 'this' -> readers must not
            t = ConcurrencyTestSupport.startThread(() -> { h.current(); h.version(); read.set(true); });
            t.join(1_000);
            assertTrue(read.get(), "current() and version() must be lock-free (volatile reads), not synchronized");
        }
    }
}
