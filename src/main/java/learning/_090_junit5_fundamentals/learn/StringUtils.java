package learning._090_junit5_fundamentals.learn;

/** Null-safe string helpers used as a class under test. */
public class StringUtils {

    public static String reverse(String s) {
        if (s == null) return null;
        return new StringBuilder(s).reverse().toString();
    }

    /** Ignores case and any non letter/digit characters. */
    public static boolean isPalindrome(String s) {
        if (s == null) return false;
        String cleaned = s.replaceAll("[^A-Za-z0-9]", "").toLowerCase();
        return !cleaned.isEmpty() && cleaned.equals(new StringBuilder(cleaned).reverse().toString());
    }

    public static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static int countWords(String s) {
        if (isBlank(s)) return 0;
        return s.trim().split("\\s+").length;
    }
}
