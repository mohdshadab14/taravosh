package learning._090_junit5_fundamentals.assignments;

import static org.junit.jupiter.api.Assertions.*;

import learning._090_junit5_fundamentals.assignments.TemperatureConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * ASSIGNMENT 2 - Doubles, exceptions and @BeforeEach
 * ------------------------------------------------------------
 * Class under test: TemperatureConverter (already implemented).
 * Hints: floating-point values need a delta in assertEquals(expected, actual, delta).
 */
class Assignment02_TemperatureConverterTest {

    private TemperatureConverter converter;

    @BeforeEach
    void setUp() {
        // TODO: create a new TemperatureConverter for every test
    }

    @Test
    void freezingPointOfWater() {
        // TODO: 0 C -> 32 F  and  32 F -> 0 C
        fail("TODO");
    }

    @Test
    void boilingPointOfWater() {
        // TODO: 100 C -> 212 F and 100 C -> 373.15 K (use a delta such as 0.001)
        fail("TODO");
    }

    @Test
    void minusFortyIsTheSameInBothScales() {
        // TODO: -40 C -> -40 F
        fail("TODO");
    }

    @Test
    void belowAbsoluteZeroIsRejected() {
        // TODO: assertThrows(IllegalArgumentException.class, ...) for celsiusToKelvin(-300)
        //       then assert the message contains "absolute zero" (ignore case) - use the returned exception
        fail("TODO");
    }

    @Test
    void exactlyAbsoluteZeroIsAllowed() {
        // TODO: assertDoesNotThrow + assertEquals(0.0, kelvin, 0.0001)
        fail("TODO");
    }
}
