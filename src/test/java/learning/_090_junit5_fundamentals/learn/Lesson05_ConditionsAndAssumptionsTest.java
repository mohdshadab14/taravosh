package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.*;

import java.time.DayOfWeek;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.*;

/**
 * LESSON 5 - Run tests only when the environment fits.
 *
 * Annotations (declarative):  skipped tests show as "skipped", not as failures
 *   @EnabledOnOs / @DisabledOnOs, @EnabledOnJre / @EnabledForJreRange,
 *   @EnabledIfSystemProperty, @EnabledIfEnvironmentVariable, @EnabledIf("methodName")
 *
 * Assumptions (programmatic): assumeTrue(...) aborts the test (reported as skipped) if false.
 *   assumingThat(cond, () -> {...}) runs only a PART of the test if the condition holds.
 */
class Lesson05_ConditionsAndAssumptionsTest {

    @Test
    @EnabledOnOs({OS.LINUX, OS.MAC})
    void onlyOnUnixLikeSystems() {
        assertEquals("/", System.getProperty("file.separator"));
    }

    @Test
    @DisabledOnOs(OS.WINDOWS)
    void notOnWindows() {
        assertNotEquals('\\', System.getProperty("file.separator").charAt(0));
    }

    @Test
    @EnabledForJreRange(min = JRE.JAVA_17)
    void java17OrNewer() {
        assertTrue(Runtime.version().feature() >= 17);
    }

    @Test
    @EnabledIfSystemProperty(named = "os.arch", matches = ".*64.*")
    void on64BitArchitectures() {
        assertTrue(System.getProperty("os.arch").contains("64"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "CI", matches = "true")
    void onlyOnContinuousIntegration() {
        assertEquals("true", System.getenv("CI"));
    }

    @Test
    @EnabledIf("isWeekday")                          // method name in the same class
    void onlyOnWeekdays() {
        assertTrue(isWeekday());
    }

    static boolean isWeekday() {
        DayOfWeek d = LocalDate.now().getDayOfWeek();
        return d != DayOfWeek.SATURDAY && d != DayOfWeek.SUNDAY;
    }

    // ---- Assumptions ----

    @Test
    void assumeTrueAbortsWhenFalse() {
        assumeTrue(System.getProperty("user.name") != null, "No user.name property");
        // Lines below only run when the assumption holds
        assertNotNull(System.getProperty("user.name"));
    }

    @Test
    void assumingThatRunsOnlyPartOfTheTest() {
        Calculator calc = new Calculator();
        assertEquals(4, calc.add(2, 2));                         // always runs

        assumingThat("CI".equals(System.getenv("ENV")),          // runs only when ENV=CI
                () -> assertEquals(10, calc.add(5, 5)));

        assertEquals(6, calc.add(3, 3));                         // always runs
    }
}
