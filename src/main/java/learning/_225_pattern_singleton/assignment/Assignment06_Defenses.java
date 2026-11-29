package learning._225_pattern_singleton.assignment;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * ASSIGNMENT 6 - Defenses (challenge)
 * -------------------------------------------------
 * a) Shield's constructor must throw IllegalStateException when the instance already exists.
 *    The first construction (the static field) must still succeed: throw only if INSTANCE != null.
 * b) clone() must throw CloneNotSupportedException and must not return a copy.
 * c) In a comment on this class, answer: why does the constructor guard not stop serialization?
 * d) In a comment, answer: why does an enum not need either of these defenses?
 *
 * Expected:
 *   reflection blocked
 *   clone blocked
 */
public class Assignment06_Defenses {

    public static final class Shield implements Cloneable {
        public static final Shield INSTANCE = new Shield();

        private Shield() {
            // TODO: reject a second construction
        }

        public static Shield getInstance() {
            return INSTANCE;
        }

        @Override
        public Shield clone() throws CloneNotSupportedException {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("getInstance=" + (Shield.getInstance() == Shield.INSTANCE));

        Constructor<Shield> ctor = Shield.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            throw new IllegalStateException("reflection created a second instance");
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof IllegalStateException) {
                System.out.println("reflection blocked");
            } else {
                throw e;
            }
        }

        try {
            Shield.getInstance().clone();
            throw new IllegalStateException("clone returned a copy");
        } catch (CloneNotSupportedException e) {
            System.out.println("clone blocked");
        }
    }
}
