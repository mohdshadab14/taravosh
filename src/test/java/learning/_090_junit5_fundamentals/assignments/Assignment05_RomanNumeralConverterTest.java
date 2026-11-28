package learning._090_junit5_fundamentals.assignments;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * ASSIGNMENT 5 - TDD (Red -> Green -> Refactor)
 * ------------------------------------------------------------
 * THESE TESTS ARE COMPLETE. Do not edit them.
 * Run them: they all FAIL (red) because RomanNumeralConverter throws UnsupportedOperationException.
 * Implement RomanNumeralConverter step by step until everything is GREEN, then refactor.
 *
 * Suggested order: toRoman for 1, 4, 9 -> table-driven algorithm -> fromRoman -> invalid input.
 */
@DisplayName("RomanNumeralConverter")
class Assignment05_RomanNumeralConverterTest {

    private RomanNumeralConverter converter;

    @BeforeEach
    void setUp() {
        converter = new RomanNumeralConverter();
    }

    private static final String CASES = """
            1, I
            3, III
            4, IV
            9, IX
            14, XIV
            40, XL
            90, XC
            400, CD
            444, CDXLIV
            1994, MCMXCIV
            2024, MMXXIV
            3999, MMMCMXCIX
            """;

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(textBlock = CASES)
    void convertsNumbersToRoman(int number, String roman) {
        assertEquals(roman, converter.toRoman(number));
    }

    @ParameterizedTest(name = "{1} -> {0}")
    @CsvSource(textBlock = CASES)
    void convertsRomanToNumbers(int number, String roman) {
        assertEquals(number, converter.fromRoman(roman));
    }

    @ParameterizedTest(name = "toRoman({0}) is rejected")
    @ValueSource(ints = {0, -1, 4000, Integer.MAX_VALUE})
    void rejectsOutOfRangeNumbers(int number) {
        assertThrows(IllegalArgumentException.class, () -> converter.toRoman(number));
    }

    @ParameterizedTest(name = "fromRoman(\"{0}\") is rejected")
    @NullAndEmptySource
    @ValueSource(strings = {"ABC", "IIII", "VX", "iv", "MMMM"})
    void rejectsInvalidRomanNumerals(String roman) {
        assertThrows(IllegalArgumentException.class, () -> converter.fromRoman(roman));
    }

    @Test
    @DisplayName("round trip: fromRoman(toRoman(n)) == n for 1..3999")
    void roundTrip() {
        for (int n = 1; n <= 3999; n++) {
            assertEquals(n, converter.fromRoman(converter.toRoman(n)), "round trip failed for " + n);
        }
    }
}
