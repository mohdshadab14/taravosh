package learning._063_synchronized_and_volatile.assignment;

import java.util.function.UnaryOperator;

/**
 * ASSIGNMENT 6 - Read-mostly configuration: volatile snapshot + synchronized writers.
 * ------------------------------------------------------------
 * A very common pattern: readers must be as cheap as possible (no locking), writers are rare.
 *
 *  - current():  returns the current Settings snapshot. NO locking. (volatile read)
 *  - replace(s): sets a new snapshot and increments version().
 *  - update(fn): atomic read-modify-write: current = fn.apply(current); version++.
 *                Many threads calling update() concurrently must NOT lose updates.
 *  - version():  number of successful replace()/update() calls so far. NO locking.
 *
 * Design:  private volatile Settings current;  private volatile int version;
 *          writers (replace/update) are synchronized, so only ONE thread writes at a time and
 *          'version++' on the volatile int is safe (single writer at a time);
 *          readers just do a volatile read of an IMMUTABLE object -> always consistent (host, port) pairs.
 *
 * Why not two separate volatile fields host and port? (see Demo09 Part 3)
 *
 * Tests: Assignment06_ConfigHolderTest
 */
public class ConfigHolder {

    // TODO: private volatile Settings current;
    // TODO: private volatile int version;

    public ConfigHolder(Settings initial) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public Settings current() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void replace(Settings settings) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void update(UnaryOperator<Settings> change) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public int version() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
