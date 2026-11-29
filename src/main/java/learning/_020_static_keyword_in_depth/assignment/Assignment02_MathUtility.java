package learning._020_static_keyword_in_depth.assignment;

/**
 * ASSIGNMENT 2 - Static Utility Methods
 * Implement pure static methods. Make the constructor private.
 */
public final class Assignment02_MathUtility {
    private Assignment02_MathUtility() { }

    public static double celsiusToFahrenheit(double celsius) {
        throw new UnsupportedOperationException("TODO");
    }

    public static int clamp(int value, int min, int max) {
        throw new UnsupportedOperationException("TODO");
    }

    public static boolean isEven(int value) {
        throw new UnsupportedOperationException("TODO");
    }

    public static void main(String[] args) {
        System.out.println(celsiusToFahrenheit(0));
        System.out.println(clamp(12, 0, 10));
        System.out.println(isEven(8));
    }
}

