package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** LESSON 2 - Tour of org.junit.jupiter.api.Assertions. */
class Lesson02_AssertionsTest {

    private final Calculator calc = new Calculator();

    @Test
    void equalityAssertions() {
        assertEquals(4, calc.add(2, 2));
        assertEquals(4, calc.add(2, 2), "2 + 2 should be 4");                       // message
        assertEquals(4, calc.add(2, 2), () -> "lazy message, built only on failure"); // Supplier
        assertNotEquals(5, calc.add(2, 2));
        assertEquals(0.3, 0.1 + 0.2, 0.0001);                                       // doubles need a delta
    }

    @Test
    void identityAssertions() {
        String a = new String("junit");
        String b = new String("junit");
        assertEquals(a, b);        // equals()
        assertNotSame(a, b);       // different objects (==)
        assertSame(a, a);          // same reference
    }

    @Test
    void nullAndBooleanAssertions() {
        assertNull(StringUtils.reverse(null));
        assertNotNull(StringUtils.reverse("abc"));
        assertTrue(StringUtils.isPalindrome("A man, a plan, a canal: Panama"));
        assertFalse(StringUtils.isPalindrome("hello"));
    }

    @Test
    void collectionAssertions() {
        assertArrayEquals(new int[]{1, 2, 3}, new int[]{1, 2, 3});

        List<Integer> expected = List.of(1, 2, 3);
        List<Integer> actual = new ArrayList<>(List.of(1, 2, 3));   // different List types still match
        assertIterableEquals(expected, actual);

        // assertLinesMatch: each expected line is a literal OR a regex
        assertLinesMatch(List.of("Hello", "ab.*"), List.of("Hello", "abcdef"));
    }

    @Test
    void groupedAssertions() {
        // assertAll runs ALL assertions and reports ALL failures (no fail-fast)
        assertAll("string utils",
                () -> assertEquals("cba", StringUtils.reverse("abc")),
                () -> assertEquals("Junit", StringUtils.capitalize("junit")),
                () -> assertEquals(3, StringUtils.countWords("one two  three")),
                () -> assertTrue(StringUtils.isBlank("   ")));
    }

    @Test
    void exceptionAssertions() {
        // assertThrows returns the exception so you can inspect it
        ArithmeticException ex = assertThrows(ArithmeticException.class, () -> calc.divide(10, 0));
        assertEquals("Cannot divide by zero", ex.getMessage());

        // subclasses are accepted; assertThrowsExactly requires the exact type
        assertThrows(RuntimeException.class, () -> calc.divide(1, 0));
        assertThrowsExactly(ArithmeticException.class, () -> calc.divide(1, 0));

        assertDoesNotThrow(() -> calc.divide(10, 2));
        int value = assertDoesNotThrow(() -> calc.divide(10, 2));   // also returns the value
        assertEquals(5, value);
    }

    @Test
    void typeAssertions() {
        Object o = Integer.valueOf(5);
        Integer i = assertInstanceOf(Integer.class, o);   // returns the cast object
        assertEquals(5, i);
    }

    @Test
    void timeoutAssertions() {
        // Runs in the SAME thread and fails AFTER the code finishes if it took too long
        assertTimeout(Duration.ofSeconds(1), () -> calc.factorial(10));
    }

    @Test
    void failExplicitly() {
        boolean unreachable = false;
        if (unreachable) {
            fail("This should never happen");   // fail() marks the test as failed
        }
    }
}
