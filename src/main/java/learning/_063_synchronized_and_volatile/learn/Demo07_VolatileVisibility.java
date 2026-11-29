package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 7 - volatile fixes visibility.
 *
 * A write to a volatile variable HAPPENS-BEFORE every subsequent read of that same variable.
 * The JIT may not cache it or hoist the read. Same program as Demo06, one keyword added.
 *
 * Also shown: the same thing done with synchronized accessors and with AtomicBoolean.
 */
public class Demo07_VolatileVisibility {

    static volatile boolean running = true;         // <-- the only change compared to Demo06

    static class SyncFlag {                          // alternative 1: synchronized accessors
        private boolean running = true;
        synchronized boolean isRunning() { return running; }
        synchronized void stop() { running = false; }
    }

    public static void main(String[] args) throws InterruptedException {
        ThreadUtil.section("volatile flag");
        Thread worker = new Thread(() -> {
            long iterations = 0;
            while (running) {
                iterations++;
            }
            System.out.println("worker saw running=false after " + iterations + " iterations");
        }, "worker");
        worker.start();
        Thread.sleep(500);
        running = false;
        worker.join(2_000);
        System.out.println("worker alive after 2 s? " + worker.isAlive() + "  (expected: false)");

        ThreadUtil.section("synchronized accessors also give visibility");
        SyncFlag flag = new SyncFlag();
        Thread worker2 = new Thread(() -> {
            long iterations = 0;
            while (flag.isRunning()) iterations++;
            System.out.println("worker2 stopped after " + iterations + " iterations");
        });
        worker2.start();
        Thread.sleep(500);
        flag.stop();
        worker2.join(2_000);
        System.out.println("worker2 alive after 2 s? " + worker2.isAlive() + "  (expected: false)");

        ThreadUtil.section("AtomicBoolean (volatile semantics + atomic operations)");
        java.util.concurrent.atomic.AtomicBoolean atomicFlag = new java.util.concurrent.atomic.AtomicBoolean(true);
        Thread worker3 = new Thread(() -> {
            long iterations = 0;
            while (atomicFlag.get()) iterations++;
            System.out.println("worker3 stopped after " + iterations + " iterations");
        });
        worker3.start();
        Thread.sleep(500);
        atomicFlag.set(false);
        worker3.join(2_000);
        System.out.println("worker3 alive after 2 s? " + worker3.isAlive() + "  (expected: false)");
    }
}
