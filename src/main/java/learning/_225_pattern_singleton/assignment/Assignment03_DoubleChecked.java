package learning._225_pattern_singleton.assignment;

/**
 * ASSIGNMENT 3 - Double-checked locking
 * -------------------------------------------------
 * Finish Cache.getInstance():
 *   - the instance field is private static volatile (you declare it)
 *   - read it once into a local variable and return that local if non-null
 *   - only if it was null, synchronize on Cache.class
 *   - inside the lock, read the field again, and construct only if it is still null
 *   - publish through the volatile field and return the local
 *
 * Dropping volatile is incorrect even if a short test still prints same=true.
 *
 * Expected:
 *   same=true
 */
public class Assignment03_DoubleChecked {

    public static final class Cache {
        private Cache() {}

        public static Cache getInstance() {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }
    }

    public static void main(String[] args) {
        Cache first = Cache.getInstance();
        Cache second = Cache.getInstance();
        System.out.println("same=" + (first == second));
    }
}
