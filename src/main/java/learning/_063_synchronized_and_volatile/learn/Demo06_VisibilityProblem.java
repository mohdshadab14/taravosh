package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 6 - The VISIBILITY problem (missing volatile).
 *
 * Threads may keep a variable in a register / CPU cache. The JIT compiler is allowed to read a
 * non-volatile field ONCE and reuse the value (hoisting the read out of the loop), so the worker
 * below may NEVER see main's write of running=false.
 *
 * Result on HotSpot is usually: "BUG: worker never saw the update" (the loop spins forever).
 * It is not guaranteed either way: that is exactly what a data race means.
 * The worker is a daemon thread so that this demo can still exit.
 * See Demo07 for the fix.
 */
public class Demo06_VisibilityProblem {

    static boolean running = true;                  // NOT volatile

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long iterations = 0;
            while (running) {                       // plain read: may be hoisted out of the loop
                iterations++;
            }
            System.out.println("worker saw running=false after " + iterations + " iterations");
        }, "worker");
        worker.setDaemon(true);
        worker.start();

        Thread.sleep(1_000);
        running = false;                            // main WRITES false...
        System.out.println("main: set running=false");

        worker.join(2_000);
        if (worker.isAlive()) {
            System.out.println("BUG: worker never saw the update (still spinning after 2 s). "
                    + "The write is not guaranteed to become visible without volatile/synchronized.");
        } else {
            System.out.println("Worker stopped this time - but nothing guaranteed it would.");
        }
    }
}
