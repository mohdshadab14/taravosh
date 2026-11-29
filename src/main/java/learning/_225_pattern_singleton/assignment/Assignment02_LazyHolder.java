package learning._225_pattern_singleton.assignment;

/**
 * ASSIGNMENT 2 - Lazy holder
 * -------------------------------------------------
 * Finish ConnectionPool so the instance is created on the first getInstance() call,
 * without synchronized and without double-checked locking.
 *
 * Add a private static nested class Holder whose static final field creates the pool.
 * getInstance() returns Holder.INSTANCE.
 *
 * The outer class must not hold the instance field itself. Touching ConnectionPool
 * (for example calling a method that does not use Holder) must not construct it.
 *
 * Expected:
 *   same=true
 */
public class Assignment02_LazyHolder {

    public static final class ConnectionPool {
        private ConnectionPool() {}

        public static ConnectionPool getInstance() {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }
    }

    public static void main(String[] args) {
        ConnectionPool first = ConnectionPool.getInstance();
        ConnectionPool second = ConnectionPool.getInstance();
        System.out.println("same=" + (first == second));
    }
}
