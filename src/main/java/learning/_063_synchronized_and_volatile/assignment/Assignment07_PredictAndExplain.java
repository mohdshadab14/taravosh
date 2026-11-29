package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 7 - Predict and explain (written answers, no tests).
 * ------------------------------------------------------------
 * For each question write your answer in the "ANSWER:" lines, THEN run/think about it and check the
 * README (sections on synchronized, volatile, happens-before). Be precise: say which guarantee is
 * missing - atomicity, visibility, or ordering.
 */
public class Assignment07_PredictAndExplain {

    // ---------------------------------------------------------------------------------------------
    // Q1. Two threads each call increment() 1,000,000 times. What can the final value of 'count' be?
    //     Is the program correct? Which guarantee is missing? Give TWO different fixes.
    static class Q1 {
        private volatile int count;
        void increment() { count++; }
    }
    // ANSWER:
    //   possible values:
    //   missing guarantee:
    //   fix 1:
    //   fix 2:

    // ---------------------------------------------------------------------------------------------
    // Q2. Thread A runs writer(), thread B runs reader(), both on the same Q2 object.
    //     reader() returns -1 when it has not seen the signal yet. Can it EVER return 0
    //     (i.e. see ready == true but value still 0)? Why / why not?  What if 'ready' were NOT volatile?
    static class Q2 {
        int value;
        volatile boolean ready;
        void writer() { value = 5; ready = true; }
        int reader() { return ready ? value : -1; }
    }
    // ANSWER (volatile ready):
    // ANSWER (plain ready):

    // ---------------------------------------------------------------------------------------------
    // Q3. Do these two methods exclude each other when called on the SAME object by different threads?
    //     On two DIFFERENT objects?   And a() with c()?
    static class Q3 {
        synchronized void a() { }
        void b() { synchronized (this) { } }
        static synchronized void c() { }
    }
    // ANSWER a() vs b() same object:
    // ANSWER a() vs b() different objects:
    // ANSWER a() vs c():

    // ---------------------------------------------------------------------------------------------
    // Q4. What is wrong with this lock? Name TWO distinct problems.
    static class Q4 {
        private final String lock = "lock";
        private Integer counter = 0;
        void inc() {
            synchronized (lock) { counter++; }
        }
        void inc2() {
            synchronized (counter) { counter++; }
        }
    }
    // ANSWER (problem with 'lock'):
    // ANSWER (problem with synchronized(counter)):

    // ---------------------------------------------------------------------------------------------
    // Q5. Why must wait() be in a while loop and not an if? What happens if you call notify() without
    //     holding the lock?
    static class Q5 {
        private boolean ready;
        synchronized void await() throws InterruptedException { if (!ready) wait(); }
        synchronized void signal() { ready = true; notifyAll(); }
    }
    // ANSWER:

    // ---------------------------------------------------------------------------------------------
    // Q6. Is this thread-safe? Explain. Is the (incorrect) double-checked locking below fixed by making
    //     'helper' final? By making it volatile? Which guarantee would be broken, and how can a thread
    //     see a non-null but half-constructed object?
    static class Q6 {
        private Helper helper;
        Helper get() {
            if (helper == null) {
                synchronized (this) {
                    if (helper == null) helper = new Helper();
                }
            }
            return helper;
        }
        static class Helper { int a = 1; int b = 2; }
    }
    // ANSWER:

    // ---------------------------------------------------------------------------------------------
    // Q7. Thread 1 runs transfer(x, y), thread 2 runs transfer(y, x) at the same time. Can this
    //     deadlock? Draw the cycle. Give two different ways to prevent it.
    static class Q7 {
        void transfer(Object from, Object to) {
            synchronized (from) {
                synchronized (to) { /* move money */ }
            }
        }
    }
    // ANSWER:

    // ---------------------------------------------------------------------------------------------
    // Q8. Choose the best tool and justify in one sentence each:
    //     a) a boolean "shutdown requested" flag read in a hot loop, written once
    //     b) a hit counter incremented by 50 threads, read once per minute
    //     c) a map where you must "add the entry if it is missing, else update it"
    //     d) a configuration object replaced every few hours, read millions of times per second
    //     e) a bank transfer touching two accounts
    //     Options: volatile / synchronized / AtomicInteger / LongAdder / ConcurrentHashMap / ReentrantLock / immutable + volatile
    // ANSWER a):
    // ANSWER b):
    // ANSWER c):
    // ANSWER d):
    // ANSWER e):

    public static void main(String[] args) {
        System.out.println("Write your answers in the comments above. Nothing to run here.");
    }
}
