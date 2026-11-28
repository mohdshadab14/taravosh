package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.DynamicNode;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * LESSON 10 - Dynamic tests created at RUNTIME.
 *
 * @TestFactory returns Stream / Collection / Iterable of DynamicNode (DynamicTest or DynamicContainer).
 * Use when the number of tests is not known at compile time (data files, DB rows, generated cases).
 * NOTE: @BeforeEach/@AfterEach run once per FACTORY method, not once per dynamic test.
 */
class Lesson10_DynamicTest {

    private final Calculator calc = new Calculator();

    @TestFactory
    Stream<DynamicTest> squaresAreNonNegative() {
        return Stream.of(-3, -1, 0, 4, 9)
                .map(n -> dynamicTest("square of " + n, () -> assertTrue(calc.multiply(n, n) >= 0)));
    }

    @TestFactory
    List<DynamicTest> explicitListOfTests() {
        return List.of(
                dynamicTest("1 + 1", () -> assertEquals(2, calc.add(1, 1))),
                dynamicTest("5 - 3", () -> assertEquals(2, calc.subtract(5, 3))));
    }

    @TestFactory
    Stream<DynamicNode> groupedDynamicTests() {
        return Stream.of(
                DynamicContainer.dynamicContainer("addition", Stream.of(
                        dynamicTest("2+2", () -> assertEquals(4, calc.add(2, 2))),
                        dynamicTest("0+0", () -> assertEquals(0, calc.add(0, 0))))),
                DynamicContainer.dynamicContainer("division", Stream.of(
                        dynamicTest("6/3", () -> assertEquals(2, calc.divide(6, 3))),
                        dynamicTest("x/0", () -> assertThrows(ArithmeticException.class, () -> calc.divide(1, 0))))));
    }
}
