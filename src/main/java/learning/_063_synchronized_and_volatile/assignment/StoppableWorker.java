package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 3 - A background worker that can be stopped (volatile flag).
 * ------------------------------------------------------------
 * start():  starts ONE background thread that loops while 'running' is true and increments 'iterations'.
 *           Calling start() a second time while running -> IllegalStateException (make this check-then-act atomic!).
 * stop():   asks the worker to stop. Must be visible to the worker thread WITHOUT locks in the loop
 *           (that is what volatile is for). Must not block.
 * awaitTermination(millis): waits up to 'millis' for the thread to finish; true if it finished.
 * isRunning(): is the flag still set?
 * getIterations(): number of loop iterations so far; readable from another thread (visibility!).
 *
 * Hint: only the worker thread writes 'iterations', so a volatile long is enough (no atomicity problem
 * with a SINGLE writer). The loop body must not call any synchronized/volatile-free-riding tricks:
 * a plain boolean flag would make the loop spin forever on HotSpot (see Demo06).
 *
 * Tests: Assignment03_StoppableWorkerTest
 */
public class StoppableWorker {

    // TODO: private volatile boolean running;
    // TODO: private volatile long iterations;
    // TODO: private Thread thread;

    public void start() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void stop() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public boolean awaitTermination(long millis) throws InterruptedException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public boolean isRunning() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public long getIterations() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
