package learning._020_static_keyword_in_depth.assignment;

import java.util.Map;

/**
 * ASSIGNMENT 3 - Static Blocks
 * Initialize SETTINGS in a static block. Reject missing or empty values with get(String).
 */
public final class Assignment03_Configuration {
    private static final Map<String, String> SETTINGS;

    static {
        // TODO: create SETTINGS and add app.name=Taravosh, environment=learning
        SETTINGS = null;
    }

    private Assignment03_Configuration() { }

    public static String get(String key) {
        throw new UnsupportedOperationException("TODO");
    }

    public static void main(String[] args) {
        System.out.println(get("app.name"));
        System.out.println(get("environment"));
    }
}

