package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.TestReporter;
import org.junit.jupiter.api.io.TempDir;

/**
 * LESSON 11 - Parameter injection: TestInfo, TestReporter, @TempDir.
 *
 * JUnit 5 methods (tests AND lifecycle methods) may declare parameters. A ParameterResolver
 * extension supplies them. Built-in resolvers: TestInfo, TestReporter, RepetitionInfo, @TempDir Path/File.
 */
class Lesson11_TestInfoAndTempDirTest {

    @BeforeEach
    void init(TestInfo info) {                         // injected into lifecycle methods too
        System.out.println("Starting: " + info.getDisplayName());
    }

    @Test
    @Tag("demo")
    void testInfoGivesMetadata(TestInfo info) {
        assertTrue(info.getTags().contains("demo"));
        assertEquals("testInfoGivesMetadata", info.getTestMethod().orElseThrow().getName());
        assertEquals(Lesson11_TestInfoAndTempDirTest.class, info.getTestClass().orElseThrow());
    }

    @Test
    void reporterPublishesKeyValuePairs(TestReporter reporter) {
        reporter.publishEntry("author", "student");     // shows up in the test report
        reporter.publishEntry("answer", "42");
        assertTrue(true);
    }

    @Test
    void tempDirIsCreatedAndDeletedAutomatically(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("notes.txt");
        Files.write(file, List.of("line one", "line two"));

        assertTrue(Files.exists(file));
        assertEquals(List.of("line one", "line two"), Files.readAllLines(file));
        // After the test the directory and its contents are deleted by JUnit.
    }
}
