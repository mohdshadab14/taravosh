package learning._225_pattern_singleton.learn;

/**
 * Eager singleton: the instance is created when the class is initialized.
 * The JVM does that exactly once, so no explicit lock is required.
 */
public class Demo01_EagerSingleton {

    static final class AppSettings {
        private static final AppSettings INSTANCE = new AppSettings();

        private AppSettings() {
            System.out.println("  constructor ran");
        }

        static AppSettings getInstance() {
            return INSTANCE;
        }
    }

    public static void main(String[] args) {
        System.out.println("1. before any call");
        AppSettings first = AppSettings.getInstance();
        System.out.println("2. after first getInstance");
        AppSettings second = AppSettings.getInstance();
        System.out.println("3. after second getInstance");

        System.out.println("same instance: " + (first == second));
    }
}
