package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

/**
 * LESSON 4 - Readable names, ordering, disabling.
 *
 * - @DisplayName gives a human-friendly name (spaces, emojis allowed).
 * - @DisplayNameGeneration(ReplaceUnderscores.class) turns method_names_like_this into sentences.
 * - @TestMethodOrder + @Order control execution order (use sparingly).
 * - @Disabled skips a test/class (always give a reason).
 */
@DisplayName("Calculator display names and order")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class Lesson04_DisplayNameAndOrderTest {

    private final Calculator calc = new Calculator();

    @Test
    @Order(1)
    @DisplayName("1 + 1 = 2")
    void simpleAddition() {
        assertEquals(2, calc.add(1, 1));
    }

    @Test
    @Order(2)
    @DisplayName("Division by zero throws ArithmeticException \uD83D\uDCA5")
    void divisionByZero() {
        assertThrows(ArithmeticException.class, () -> calc.divide(1, 0));
    }

    @Test
    @Order(3)
    @Disabled("Demonstration of @Disabled: feature not implemented yet")
    void notReadyYet() {
        fail("Never runs");
    }

    // ---- A second class showing the name generator ----

    @Nested
    @DisplayNameGeneration(DisplayNameGenerator.ReplaceUnderscores.class)
    class Generated_names {

        @Test
        void factorial_of_five_is_120() {          // shown as "factorial of five is 120"
            assertEquals(120, calc.factorial(5));
        }

        @Test
        void factorial_of_negative_number_is_rejected() {
            assertThrows(IllegalArgumentException.class, () -> calc.factorial(-1));
        }
    }
}
