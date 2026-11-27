package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import learning._090_junit5_fundamentals.learn.Calculator;
import org.junit.jupiter.api.Test;

/**
 * LESSON 1 - Your first JUnit 5 test.
 *
 * - A test is a method annotated with @Test (org.junit.jupiter.api.Test, NOT org.junit.Test from JUnit 4).
 * - Test classes and methods can be package-private. They must not be private or static.
 * - Test methods return void.
 * - Pattern: Arrange -> Act -> Assert (AAA).
 * - A test PASSES if it finishes without an exception, FAILS on AssertionFailedError, and
 *   is reported as an ERROR on any other exception.
 */
class Lesson01_FirstTest {

    private final Calculator calculator = new Calculator();   // new instance per test (see Lesson 3)

    @Test
    void addsTwoNumbers() {
        // Arrange
        int a = 2, b = 3;
        // Act
        int result = calculator.add(a, b);
        // Assert  (expected first, actual second!)
        assertEquals(5, result);
    }

    @Test
    void subtractsTwoNumbers() {
        assertEquals(-1, calculator.subtract(2, 3));
    }

    @Test
    void multipliesByZeroGivesZero() {
        assertEquals(0, calculator.multiply(12345, 0));
    }

    @Test
    void evenAndOddDetection() {
        assertTrue(calculator.isEven(10));
        assertFalse(calculator.isEven(7));
    }
}
