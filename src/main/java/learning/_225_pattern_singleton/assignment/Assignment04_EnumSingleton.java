package learning._225_pattern_singleton.assignment;

import java.util.List;

/**
 * ASSIGNMENT 4 - Enum singleton
 * -------------------------------------------------
 * Registry is already an enum with one constant. Finish it:
 *   - register(name) remembers the name on INSTANCE
 *   - names() returns the names registered so far, in order
 *   - names() returns a copy (List.copyOf). The caller must not be able to add to the internal list.
 *
 * Do not add a second enum constant.
 *
 * Expected:
 *   same=true
 *   [orders, billing]
 */
public class Assignment04_EnumSingleton {

    public enum Registry {
        INSTANCE;

        public void register(String name) {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }

        public List<String> names() {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }
    }

    public static void main(String[] args) {
        System.out.println("same=" + (Registry.INSTANCE == Registry.valueOf("INSTANCE")));
        Registry.INSTANCE.register("orders");
        Registry.valueOf("INSTANCE").register("billing");
        System.out.println(Registry.INSTANCE.names());
    }
}
