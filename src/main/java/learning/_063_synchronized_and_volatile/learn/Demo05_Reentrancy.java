package learning._063_synchronized_and_volatile.learn;

/**
 * DEMO 5 - Reentrancy: a thread that already holds a lock may acquire it again.
 *
 * Without reentrancy, a synchronized method calling another synchronized method of the same object
 * (or recursion, or an overriding method calling super.method()) would deadlock with itself.
 * The JVM keeps a hold count per lock; the lock is released when the count drops to zero.
 */
public class Demo05_Reentrancy {

    static class Printer {
        synchronized void outer() {
            System.out.println("outer(): holdsLock(this) = " + Thread.holdsLock(this));
            inner();                                   // re-acquires the SAME lock: allowed
            System.out.println("outer(): still holds lock after inner() returned = " + Thread.holdsLock(this));
        }

        synchronized void inner() {
            System.out.println("  inner(): holdsLock(this) = " + Thread.holdsLock(this));
        }

        synchronized long factorial(int n) {          // recursion re-enters the same lock n times
            return n <= 1 ? 1 : n * factorial(n - 1);
        }
    }

    static class Base {
        synchronized String describe() { return "Base"; }
    }

    static class Derived extends Base {
        @Override
        synchronized String describe() {              // locks 'this', then super.describe() locks 'this' again
            return "Derived+" + super.describe();
        }
    }

    public static void main(String[] args) {
        ThreadUtil.section("Nested synchronized call on the same object");
        Printer p = new Printer();
        p.outer();
        System.out.println("after outer(): holdsLock(p) = " + Thread.holdsLock(p));

        ThreadUtil.section("Recursion through a synchronized method");
        System.out.println("factorial(10) = " + p.factorial(10));

        ThreadUtil.section("Overriding method calling super (both synchronized)");
        System.out.println(new Derived().describe());

        ThreadUtil.section("Reentrancy is per THREAD");
        Thread other = new Thread(() ->
                System.out.println("other thread holdsLock(p) = " + Thread.holdsLock(p)));
        synchronized (p) {
            other.start();
            ThreadUtil.sleep(100);
            System.out.println("main holds p's lock while the other thread checks (it does not).");
        }
    }
}
