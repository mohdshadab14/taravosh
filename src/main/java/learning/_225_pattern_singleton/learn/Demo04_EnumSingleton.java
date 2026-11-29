package learning._225_pattern_singleton.learn;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Enum singleton: one constant, created by the JVM.
 * Serialization returns that same constant. There is no public constructor.
 */
public class Demo04_EnumSingleton {

    enum Registry implements Serializable {
        INSTANCE;

        private final List<String> names = new ArrayList<>();

        void register(String name) {
            names.add(name);
        }

        List<String> names() {
            return List.copyOf(names);
        }
    }

    public static void main(String[] args) throws Exception {
        Registry.INSTANCE.register("orders");

        Registry again = Registry.valueOf("INSTANCE");
        again.register("billing");

        System.out.println("same constant : " + (Registry.INSTANCE == again));
        System.out.println("shared state  : " + Registry.INSTANCE.names());

        Registry restored = (Registry) roundTrip(Registry.INSTANCE);
        System.out.println("after bytes   : " + (restored == Registry.INSTANCE));
        System.out.println("state kept    : " + restored.names());
    }

    static Object roundTrip(Object value) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }
}
