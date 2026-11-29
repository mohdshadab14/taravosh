package learning._225_pattern_singleton.assignment;

/**
 * ASSIGNMENT 1 - Eager singleton
 * -------------------------------------------------
 * Finish AppSettings:
 *   - a private constructor
 *   - a private static final field that holds the one instance
 *   - getInstance() returns that field
 * Do not create the instance inside getInstance(). It must already exist when the class is initialized.
 *
 * Expected:
 *   same=true
 */
public class Assignment01_EagerSingleton {

    public static final class AppSettings {
        private AppSettings() {}

        public static AppSettings getInstance() {
            // TODO
            throw new UnsupportedOperationException("TODO");
        }
    }

    public static void main(String[] args) {
        AppSettings first = AppSettings.getInstance();
        AppSettings second = AppSettings.getInstance();
        System.out.println("same=" + (first == second));
    }
}
