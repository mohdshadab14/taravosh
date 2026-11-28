package learning._090_junit5_fundamentals.assignments;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import java.io.IOException;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

/**
 * ASSIGNMENT 6 - Dynamic tests, @TempDir, @Tag, @Timeout, assumptions
 * ------------------------------------------------------------
 * Classes under test: DateUtils, WordCounter (already implemented).
 */
class Assignment06_DynamicTempDirTagsTest {

    // a) @TestFactory generating one DynamicTest per year.
    //    Leap years: 1996, 2000, 2024      Non-leap: 1900, 2023, 2100
    //    TODO: build a Stream<DynamicTest> with names like "2000 is a leap year"
    @TestFactory
    Stream<DynamicTest> leapYears() {
        // TODO: return Stream.of(...).map(year -> dynamicTest(name, () -> ...))
        return Stream.of(dynamicTest("TODO", () -> fail("TODO: generate real dynamic tests")));
    }

    // b) @TempDir: write files into a temporary directory and count the words.
    //    TODO 1: file with "hello junit five" -> 3
    //    TODO 2: empty file -> 0
    //    TODO 3: words spread over several lines and with extra spaces
    @Test
    void countsWordsInFile(@TempDir Path tempDir) throws IOException {
        // TODO: Files.writeString(tempDir.resolve("a.txt"), "...");  assertEquals(3, new WordCounter().countWords(file))
        fail("TODO");
    }

    @Test
    void missingFileThrowsIOException(@TempDir Path tempDir) {
        // TODO: assertThrows(IOException.class, () -> new WordCounter().countWords(tempDir.resolve("nope.txt")))
        fail("TODO");
    }

    // c) @Tag + @Timeout
    //    TODO: add @Tag("fast") and @Timeout(1) (seconds) to this test, then test 1_000_000 years quickly.
    @Test
    void leapYearCheckIsFast() {
        // TODO: loop over a million years calling DateUtils.isLeapYear; assert that year 4_000_000 is a leap year
        fail("TODO");
    }

    // d) Assumptions
    //    TODO: assumeTrue(System.getProperty("os.name") != null) first, then assert something.
    @Test
    void assumptionExample() {
        // TODO
        fail("TODO");
    }
}
