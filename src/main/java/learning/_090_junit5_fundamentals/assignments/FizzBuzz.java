package learning._090_junit5_fundamentals.assignments;

public class FizzBuzz {

    /** 1..n: multiples of 3 -> "Fizz", of 5 -> "Buzz", of both -> "FizzBuzz", otherwise the number. n must be >= 1. */
    public String convert(int n) {
        if (n < 1) throw new IllegalArgumentException("n must be >= 1");
        if (n % 15 == 0) return "FizzBuzz";
        if (n % 3 == 0) return "Fizz";
        if (n % 5 == 0) return "Buzz";
        return String.valueOf(n);
    }
}
