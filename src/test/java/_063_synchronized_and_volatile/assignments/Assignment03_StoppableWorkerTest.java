package _063_synchronized_and_volatile.assignments;

import static org.junit.jupiter.api.Assertions.*;

import learning._063_synchronized_and_volatile.assignment.StoppableWorker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for Assignment 3: StoppableWorker (volatile flag). */
class Assignment03_StoppableWorkerTest {

    @Test
    @DisplayName("worker runs, counts and stops promptly after stop()")
    void startsAndStops() throws Exception {
        StoppableWorker w = new StoppableWorker();
        w.start();
        assertTrue(w.isRunning());
        Thread.sleep(200);
        assertTrue(w.getIterations() > 0, "worker should have made progress (and the count must be visible)");
        w.stop();
        assertTrue(w.awaitTermination(2_000), "worker must see the stop request (hint: volatile)");
        assertFalse(w.isRunning());
    }

    @Test
    @DisplayName("iteration count only goes up and is visible while running")
    void iterationsAreVisible() throws Exception {
        StoppableWorker w = new StoppableWorker();
        w.start();
        Thread.sleep(100);
        long first = w.getIterations();
        Thread.sleep(200);
        long second = w.getIterations();
        w.stop();
        assertTrue(w.awaitTermination(2_000));
        assertTrue(second > first, "getIterations() should keep growing while the worker runs (visibility)");
    }

    @Test
    @DisplayName("starting twice throws IllegalStateException")
    void doubleStartIsRejected() throws Exception {
        StoppableWorker w = new StoppableWorker();
        w.start();
        try {
            assertThrows(IllegalStateException.class, w::start);
        } finally {
            w.stop();
            assertTrue(w.awaitTermination(2_000));
        }
    }

    @Test
    @DisplayName("awaitTermination returns false while still running")
    void awaitReturnsFalseWhileRunning() throws Exception {
        StoppableWorker w = new StoppableWorker();
        w.start();
        try {
            assertFalse(w.awaitTermination(100));
        } finally {
            w.stop();
            assertTrue(w.awaitTermination(2_000));
        }
    }

    @Test
    @DisplayName("the stop flag is volatile (or an AtomicBoolean) - structure check")
    void stopFlagIsVolatile() {
        boolean found = false;
        for (java.lang.reflect.Field f : StoppableWorker.class.getDeclaredFields()) {
            boolean volatileBoolean = f.getType() == boolean.class && java.lang.reflect.Modifier.isVolatile(f.getModifiers());
            boolean atomicBoolean = f.getType() == java.util.concurrent.atomic.AtomicBoolean.class;
            if (volatileBoolean || atomicBoolean) found = true;
        }
        assertTrue(found, "declare the stop flag as 'volatile boolean' (or AtomicBoolean). "
                + "A plain boolean has no visibility guarantee - see Demo06. "
                + "(The loop might still seem to work because another volatile write sits in the loop, but that is luck, not a guarantee.)");
    }
}
