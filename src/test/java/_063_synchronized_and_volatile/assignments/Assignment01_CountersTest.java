package _063_synchronized_and_volatile.assignments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;

import learning._063_synchronized_and_volatile.assignment.LockedCounter;
import learning._063_synchronized_and_volatile.assignment.SafeCounter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for Assignment 1: SafeCounter (synchronized methods) and LockedCounter (private lock). */
class Assignment01_CountersTest {

    @Test
    @DisplayName("SafeCounter: basic behaviour")
    void safeCounterBasics() {
        SafeCounter c = new SafeCounter();
        c.increment();
        c.increment();
        c.decrement();
        assertEquals(1, c.get());
        assertEquals(11, c.addAndGet(10));
    }

    @Test
    @DisplayName("SafeCounter: no lost updates with 8 threads")
    void safeCounterConcurrent() {
        SafeCounter c = new SafeCounter();
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(8, () -> {
                    for (int i = 0; i < 50_000; i++) c.increment();
                    for (int i = 0; i < 10_000; i++) c.decrement();
                }));
        assertEquals(8 * 40_000, c.get());
    }

    @Test
    @DisplayName("SafeCounter: locks on 'this' (increment blocks while the test holds the monitor)")
    void safeCounterLocksOnThis() throws Exception {
        SafeCounter c = new SafeCounter();
        AtomicBoolean finished = new AtomicBoolean();
        Thread t;
        synchronized (c) {
            t = ConcurrencyTestSupport.startThread(() -> { c.increment(); finished.set(true); });
            Thread.sleep(300);
            assertFalse(finished.get(), "increment() should be blocked while another thread holds the counter's monitor");
        }
        t.join(2_000);
        assertTrue(finished.get(), "increment() should complete after the monitor is released");
        assertEquals(1, c.get());
    }

    @Test
    @DisplayName("LockedCounter: basic behaviour")
    void lockedCounterBasics() {
        LockedCounter c = new LockedCounter();
        c.increment();
        c.increment();
        c.decrement();
        assertEquals(1, c.get());
        assertEquals(11, c.addAndGet(10));
    }

    @Test
    @DisplayName("LockedCounter: no lost updates with 8 threads")
    void lockedCounterConcurrent() {
        LockedCounter c = new LockedCounter();
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(8, () -> {
                    for (int i = 0; i < 50_000; i++) c.increment();
                    for (int i = 0; i < 10_000; i++) c.decrement();
                }));
        assertEquals(8 * 40_000, c.get());
    }

    @Test
    @DisplayName("LockedCounter: uses a PRIVATE lock (holding the counter's monitor must not block it)")
    void lockedCounterUsesPrivateLock() throws Exception {
        LockedCounter c = new LockedCounter();
        AtomicBoolean finished = new AtomicBoolean();
        Thread t;
        synchronized (c) {
            t = ConcurrencyTestSupport.startThread(() -> { c.increment(); finished.set(true); });
            t.join(1_000);
            assertTrue(finished.get(), "increment() must not need the counter's own monitor");
        }
        assertEquals(1, c.get());
    }
}
