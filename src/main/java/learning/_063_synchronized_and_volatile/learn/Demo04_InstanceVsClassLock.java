package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 4 - WHICH lock am I holding?  (timings prove it)
 *
 * Each task sleeps 300 ms while holding its lock.
 *   Same lock    -> tasks run one after another  ~600 ms
 *   Different locks -> tasks run in parallel     ~300 ms
 */
public class Demo04_InstanceVsClassLock {

    static class Worker {
        synchronized void instanceWork() { ThreadUtil.sleep(300); }              // lock: this

        static synchronized void staticWork() { ThreadUtil.sleep(300); }         // lock: Worker.class
    }

    private static long run(Runnable first, Runnable second) {
        return ThreadUtil.timeMillis(() -> {
            Thread a = new Thread(first);
            Thread b = new Thread(second);
            a.start();
            b.start();
            try {
                a.join();
                b.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    public static void main(String[] args) {
        Worker w1 = new Worker();
        Worker w2 = new Worker();

        ThreadUtil.section("Lock identity decides concurrency");
        System.out.printf("A) instance method, DIFFERENT objects : %4d ms (expect ~300, parallel)%n",
                run(w1::instanceWork, w2::instanceWork));
        System.out.printf("B) instance method, SAME object       : %4d ms (expect ~600, serialised)%n",
                run(w1::instanceWork, w1::instanceWork));
        System.out.printf("C) two static methods                 : %4d ms (expect ~600, one class lock)%n",
                run(Worker::staticWork, Worker::staticWork));
        System.out.printf("D) instance method + static method    : %4d ms (expect ~300, this vs Worker.class)%n",
                run(w1::instanceWork, Worker::staticWork));
    }
}
