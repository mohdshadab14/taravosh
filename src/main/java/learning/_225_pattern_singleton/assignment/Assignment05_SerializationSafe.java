package learning._225_pattern_singleton.assignment;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * ASSIGNMENT 5 - Serialization
 * -------------------------------------------------
 * Snapshot is an eager singleton and it is Serializable.
 * ObjectInputStream does not call your constructor, so a round trip produces a second object
 * unless readResolve() returns the canonical instance.
 *
 * Finish readResolve() so it returns INSTANCE.
 *
 * Expected:
 *   same=true
 *   canonical
 */
public class Assignment05_SerializationSafe {

    public static final class Snapshot implements Serializable {
        @java.io.Serial
        private static final long serialVersionUID = 1L;

        public static final Snapshot INSTANCE = new Snapshot("canonical");

        private final String label;

        private Snapshot(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        @java.io.Serial
        private Object readResolve() {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }
    }

    public static Snapshot roundTrip(Snapshot original) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(original);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (Snapshot) in.readObject();
        }
    }

    public static void main(String[] args) throws Exception {
        Snapshot again = roundTrip(Snapshot.INSTANCE);
        System.out.println("same=" + (again == Snapshot.INSTANCE));
        System.out.println(again.label());
    }
}
