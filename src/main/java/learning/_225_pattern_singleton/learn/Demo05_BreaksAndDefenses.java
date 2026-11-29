package learning._225_pattern_singleton.learn;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

/**
 * A private constructor stops ordinary {@code new}. Reflection, serialization, and clone do not use that door.
 */
public class Demo05_BreaksAndDefenses {

    static final class Open {
        static final Open INSTANCE = new Open();

        private Open() {}
    }

    /** Stops a second reflective construction. Does nothing for serialization or clone. */
    static final class Guarded implements Serializable {
        static final Guarded INSTANCE = new Guarded();

        private Guarded() {
            if (INSTANCE != null) {
                throw new IllegalStateException("already created");
            }
        }
    }

    static final class Resolved implements Serializable {
        static final Resolved INSTANCE = new Resolved();

        private Resolved() {}

        private Object readResolve() {
            return INSTANCE;
        }
    }

    static final class Copied implements Cloneable {
        static final Copied INSTANCE = new Copied();

        private Copied() {}

        @Override
        public Copied clone() {
            try {
                return (Copied) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new AssertionError(e);
            }
        }
    }

    enum Sealed {
        INSTANCE
    }

    public static void main(String[] args) throws Exception {
        Open reflected = (Open) newInstance(Open.class);
        System.out.println("reflection == original     : " + (reflected == Open.INSTANCE));

        try {
            newInstance(Guarded.class);
            System.out.println("guarded reflection         : created a second instance");
        } catch (InvocationTargetException e) {
            System.out.println("guarded reflection         : " + e.getCause().getClass().getSimpleName());
        }

        Guarded serialized = (Guarded) roundTrip(Guarded.INSTANCE);
        System.out.println("serialization skips ctor   : " + (serialized != Guarded.INSTANCE));

        Resolved resolved = (Resolved) roundTrip(Resolved.INSTANCE);
        System.out.println("readResolve keeps instance : " + (resolved == Resolved.INSTANCE));

        System.out.println("clone == original          : " + (Copied.INSTANCE.clone() == Copied.INSTANCE));

        try {
            Constructor<?> ctor = Sealed.class.getDeclaredConstructors()[0];
            ctor.setAccessible(true);
            ctor.newInstance("INSTANCE", 0);
            System.out.println("enum reflection            : created a second constant");
        } catch (IllegalArgumentException e) {
            System.out.println("enum reflection            : " + e.getMessage());
        }

        Sealed restored = (Sealed) roundTrip(Sealed.INSTANCE);
        System.out.println("enum serialization ==      : " + (restored == Sealed.INSTANCE));
    }

    private static Object newInstance(Class<?> type) throws Exception {
        Constructor<?> ctor = type.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    private static Object roundTrip(Object value) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }
}
