package learning._020_static_keyword_in_depth.assignment;

import java.util.ArrayList;
import java.util.List;

/**
 * ASSIGNMENT 4 - Initialization Order
 * Add static and instance lifecycle events in the required order.
 * Expected static events occur only once; instance events occur for every object.
 */
public class Assignment04_InitializationOrder {
    private static final List<String> EVENTS = new ArrayList<>();

    static { EVENTS.add("static-block"); }

    private final String instanceField = record("instance-field");

    { record("instance-block"); }

    public Assignment04_InitializationOrder() { record("constructor"); }

    private static String record(String event) {
        EVENTS.add(event);
        return event;
    }

    public static List<String> snapshot() {
        throw new UnsupportedOperationException("TODO");
    }

    public static void main(String[] args) {
        System.out.println("before=" + snapshot());
        new Assignment04_InitializationOrder();
        System.out.println("after=" + snapshot());
    }
}

