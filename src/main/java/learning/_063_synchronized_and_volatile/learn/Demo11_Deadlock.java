package learning._063_synchronized_and_volatile.learn;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

/**
 * DEMO 11 - Deadlock: two threads each hold a lock the other one needs.
 *
 * Four conditions (all needed): mutual exclusion, hold-and-wait, no preemption, circular wait.
 * Easiest fix: break the circular wait by ALWAYS acquiring locks in the same global order.
 * Other tools: tryLock with timeout (ReentrantLock), a single coarse lock, avoid calling
 * foreign code while holding a lock.
 *
 * The deadlocked threads are daemons so this demo can finish. In a real incident you find them with
 * a thread dump (jstack <pid> or kill -3) - it prints "Found one Java-level deadlock".
 */
public class Demo11_Deadlock {

    static final Object LOCK_A = new Object();
    static final Object LOCK_B = new Object();

    // Fresh locks for part 2: the deadlocked threads of part 1 will hold LOCK_A / LOCK_B forever.
    static final Object ORDERED_FIRST = new Object();
    static final Object ORDERED_SECOND = new Object();

    public static void main(String[] args) {
        ThreadUtil.section("1) Opposite lock order -> deadlock");
        Thread t1 = new Thread(() -> {
            synchronized (LOCK_A) {
                ThreadUtil.sleep(100);                   // make sure t2 holds B by now
                synchronized (LOCK_B) {
                    System.out.println("t1 got both locks (never printed)");
                }
            }
        }, "t1");
        Thread t2 = new Thread(() -> {
            synchronized (LOCK_B) {
                ThreadUtil.sleep(100);
                synchronized (LOCK_A) {
                    System.out.println("t2 got both locks (never printed)");
                }
            }
        }, "t2");
        t1.setDaemon(true);
        t2.setDaemon(true);
        t1.start();
        t2.start();
        ThreadUtil.sleep(600);

        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long[] ids = mx.findDeadlockedThreads();
        if (ids == null) {
            System.out.println("No deadlock detected (unexpected).");
        } else {
            System.out.println("Deadlock detected between " + ids.length + " threads:");
            for (ThreadInfo info : mx.getThreadInfo(ids)) {
                System.out.printf("  %s is BLOCKED waiting for %s which is held by %s%n",
                        info.getThreadName(), shorten(info.getLockName()), info.getLockOwnerName());
            }
        }

        ThreadUtil.section("2) Same lock order everywhere -> no deadlock");
        Thread f1 = new Thread(() -> lockInOrder("f1"));
        Thread f2 = new Thread(() -> lockInOrder("f2"));
        f1.start();
        f2.start();
        try {
            f1.join(2_000);
            f2.join(2_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("both finished? " + (!f1.isAlive() && !f2.isAlive()));
    }

    private static void lockInOrder(String name) {
        synchronized (ORDERED_FIRST) {                   // ALWAYS "first" first...
            ThreadUtil.sleep(100);
            synchronized (ORDERED_SECOND) {              // ...then "second"
                System.out.println(name + " acquired first then second");
            }
        }
    }

    private static String shorten(String lockName) {
        return lockName == null ? "?" : lockName.substring(lockName.lastIndexOf('.') + 1);
    }
}
