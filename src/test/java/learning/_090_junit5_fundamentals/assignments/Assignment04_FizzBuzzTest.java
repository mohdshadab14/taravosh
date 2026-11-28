package learning._090_junit5_fundamentals.assignments;

import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

/**
 * ASSIGNMENT 4 - Parameterized tests
 * ------------------------------------------------------------
 * Class under test: FizzBuzz (already implemented).
 * Complete each test using the argument source named in its comment.
 * Give every test a readable name = "..." template.
 */
class Assignment04_FizzBuzzTest {

    private final FizzBuzz fizzBuzz = new FizzBuzz();

    // TODO: @ParameterizedTest + @ValueSource(ints = {3, 6, 9, 12, 18}) -> expect "Fizz"
    //       (replace this comment with the annotated method)

    // TODO: @ParameterizedTest + @ValueSource(ints = {5, 10, 20, 25}) -> expect "Buzz"

    // TODO: @ParameterizedTest + @CsvSource with rows "15,FizzBuzz", "30,FizzBuzz", "45,FizzBuzz",
    //       "1,1", "2,2", "4,4", "7,7"   -> assertEquals(expected, fizzBuzz.convert(input))

    // TODO: @ParameterizedTest + @MethodSource("invalidInputs") that returns a Stream<Arguments>
    //       (or Stream<Integer>) with 0, -1, -100 -> assertThrows(IllegalArgumentException.class, ...)

    // TODO (BONUS): @CsvFileSource(resources = "/learning/090-junit5-fundamentals/assignments/fizzbuzz.csv", numLinesToSkip = 1)
    //       create src/test/resources/learning/090-junit5-fundamentals/assignments/fizzbuzz.csv with header "number,expected" and 15 rows (1..15).

    // This placeholder keeps the class valid until you add real tests. Delete it when done.
    @org.junit.jupiter.api.Test
    void placeholder() {
        org.junit.jupiter.api.Assertions.fail("TODO: write the parameterized tests described above");
    }

    @SuppressWarnings("unused")
    private static Stream<Arguments> invalidInputs() {
        return Stream.empty(); // TODO: return the invalid inputs
    }
}
