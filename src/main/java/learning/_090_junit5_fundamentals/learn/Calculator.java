package learning._090_junit5_fundamentals.learn;

/** Simple class under test. */
public class Calculator {

    public int add(int a, int b)      { return a + b; }
    public int subtract(int a, int b) { return a - b; }
    public int multiply(int a, int b) { return a * b; }

    /** Integer division. Throws ArithmeticException when b == 0. */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new ArithmeticException("Cannot divide by zero");
        }
        return a / b;
    }

    public double average(double... values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("At least one value required");
        }
        double sum = 0;
        for (double v : values) sum += v;
        return sum / values.length;
    }

    public boolean isEven(int n) { return n % 2 == 0; }

    public boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; (long) i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public long factorial(int n) {
        if (n < 0 || n > 20) {
            throw new IllegalArgumentException("n must be between 0 and 20 but was " + n);
        }
        long result = 1;
        for (int i = 2; i <= n; i++) result *= i;
        return result;
    }
}
