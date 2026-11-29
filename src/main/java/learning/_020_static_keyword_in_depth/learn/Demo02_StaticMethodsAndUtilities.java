package learning._020_static_keyword_in_depth.learn;

public class Demo02_StaticMethodsAndUtilities {
    private Demo02_StaticMethodsAndUtilities() { }

    static double celsiusToFahrenheit(double celsius) {
        return celsius * 9 / 5 + 32;
    }

    static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    public static final class Factory {
        private Factory() { }
        static String of(String value) { return value.trim().toUpperCase(); }
    }

    public static void main(String[] args) {
        System.out.println("0 C = " + celsiusToFahrenheit(0) + " F");
        System.out.println("25 C = " + celsiusToFahrenheit(25) + " F");
        System.out.println("isInRange(5, 1, 10) = " + isInRange(5, 1, 10));
        System.out.println("factory = " + Factory.of(" java "));
    }
}

