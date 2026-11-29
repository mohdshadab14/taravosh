package learning._225_pattern_singleton.learn;

/**
 * Patterns that compile and still fail the "one instance" rule.
 */
public class Demo06_CommonMistakes {

    /** A factory, not a singleton. */
    static final class Fresh {
        private Fresh() {}

        static Fresh getInstance() {
            return new Fresh();
        }
    }

    /** The constructor is public, so getInstance is optional. */
    static final class OpenDoor {
        public OpenDoor() {}

        static OpenDoor getInstance() {
            return new OpenDoor();
        }
    }

    /** Not final: any class in this package can replace the instance. */
    static class Swappable {
        static Swappable INSTANCE = new Swappable();
    }

    /** One instance means one piece of mutable state. Callers share it. */
    static final class Counter {
        static final Counter INSTANCE = new Counter();
        private int value;

        private Counter() {}

        void add() {
            value++;
        }

        int value() {
            return value;
        }
    }

    public static void main(String[] args) {
        System.out.println("new on every call : " + (Fresh.getInstance() == Fresh.getInstance()));

        OpenDoor a = new OpenDoor();
        OpenDoor b = OpenDoor.getInstance();
        System.out.println("public ctor       : " + (a == b));

        Swappable.INSTANCE = new Swappable();
        System.out.println("field reassigned  : instance replaced from outside");

        Counter first = Counter.INSTANCE;
        Counter second = Counter.INSTANCE;
        first.add();
        second.add();
        System.out.println("shared mutation   : " + first.value() + " (both callers touched the same object)");
    }
}
