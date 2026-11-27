package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

/**
 * LESSON 6 - Parameterized tests: one test method, many inputs.
 *
 * Replace @Test with @ParameterizedTest and add ONE argument source:
 *   @ValueSource         - one argument from literals (ints, strings, doubles, ...)
 *   @NullSource / @EmptySource / @NullAndEmptySource
 *   @EnumSource          - enum constants (names / mode INCLUDE|EXCLUDE|MATCH_ANY)
 *   @CsvSource           - several arguments per row, inline
 *   @CsvFileSource       - rows from a classpath file (here src/test/resources/learning/090-junit5-fundamentals/learn/scores.csv)
 *   @MethodSource        - a static factory method returning Stream/Iterable of Arguments
 *   @ArgumentsSource     - a custom ArgumentsProvider class
 *
 * Needs the junit-jupiter-params artifact (included in "junit-jupiter" aggregator).
 * {0}, {1}... in name = argument placeholders; {displayName}, {index} also available.
 */
class Lesson06_ParameterizedTest {

    private final Calculator calc = new Calculator();

    // ---- @ValueSource ----
    @ParameterizedTest
    @ValueSource(ints = {2, 4, 6, 100, -8})
    void evenNumbers(int n) {
        assertTrue(calc.isEven(n));
    }

    @ParameterizedTest(name = "\"{0}\" is a palindrome")
    @ValueSource(strings = {"racecar", "Level", "A man, a plan, a canal: Panama"})
    void palindromes(String text) {
        assertTrue(StringUtils.isPalindrome(text));
    }

    // ---- null / empty ----
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    void blankStrings(String text) {
        assertTrue(StringUtils.isBlank(text));
    }

    // ---- @EnumSource ----
    @ParameterizedTest
    @EnumSource(Grade.class)
    void everyGradeHasNonNegativeMinScore(Grade grade) {
        assertTrue(grade.getMinScore() >= 0);
    }

    @ParameterizedTest
    @EnumSource(value = Grade.class, names = {"D", "F"}, mode = EnumSource.Mode.EXCLUDE)
    void passingGradesStartAtSeventy(Grade grade) {
        assertTrue(grade.getMinScore() >= 70);
    }

    // ---- @CsvSource: inputs AND expected value ----
    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource({
            "1,  2,  3",
            "0,  0,  0",
            "-5, 5,  0",
            "100, 200, 300"
    })
    void addition(int a, int b, int expected) {
        assertEquals(expected, calc.add(a, b));
    }

    @ParameterizedTest(name = "reverse(\"{0}\") = \"{1}\"")
    @CsvSource(value = {"abc:cba", "a:a", "'':''"}, delimiter = ':')   // custom delimiter, '' = empty string
    void reverseStrings(String input, String expected) {
        assertEquals(expected, StringUtils.reverse(input));
    }

    // ---- @CsvFileSource (src/test/resources/.../learn/scores.csv) ----
    @ParameterizedTest(name = "score {0} -> grade {1}")
    @CsvFileSource(resources = "/learning/_090_junit5_fundamentals/learn/scores.csv", numLinesToSkip = 1)
    void gradesFromFile(int score, Grade expected) {      // "A" is converted to Grade.A automatically
        assertEquals(expected, Grade.fromScore(score));
    }

    // ---- @MethodSource ----
    @ParameterizedTest(name = "{0} is prime? {1}")
    @MethodSource("primeCases")
    void primeChecks(int n, boolean expected) {
        assertEquals(expected, calc.isPrime(n));
    }

    static Stream<Arguments> primeCases() {                // must be static (unless PER_CLASS)
        return Stream.of(
                Arguments.of(1, false),
                Arguments.of(2, true),
                Arguments.of(15, false),
                Arguments.of(17, true),
                Arguments.of(97, true));
    }

    // ---- Implicit conversion ----
    @ParameterizedTest
    @ValueSource(strings = {"2024-02-29", "2000-01-01"})
    void stringsConvertToLocalDate(java.time.LocalDate date) {   // String -> LocalDate automatically
        assertNotNull(date);
    }

    // ---- @ArgumentsSource: reusable custom provider ----
    @ParameterizedTest
    @ArgumentsSource(NonPalindromeProvider.class)
    void nonPalindromes(String text) {
        assertFalse(StringUtils.isPalindrome(text));
    }

    static class NonPalindromeProvider implements ArgumentsProvider {
        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of("hello", "junit", "abca").map(Arguments::of);
        }
    }
}
