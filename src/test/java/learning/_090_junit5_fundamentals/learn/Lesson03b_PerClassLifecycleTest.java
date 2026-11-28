package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.TestInstance.Lifecycle;

/**
 * LESSON 3b - @TestInstance(PER_CLASS): ONE instance for all tests.
 *
 * - @BeforeAll / @AfterAll may be NON-static.
 * - Fields are shared, so tests can influence each other -> use @TestMethodOrder if you depend on it
 *   (generally avoid; tests should be independent).
 * - Useful for expensive setup or in @Nested classes that need @BeforeAll.
 * - Default can be changed globally: junit.jupiter.testinstance.lifecycle.default = per_class
 */
@TestInstance(Lifecycle.PER_CLASS)
class Lesson03b_PerClassLifecycleTest {

    private int counter = 0;
    private StringBuilder log;

    @BeforeAll
    void setUpOnce() {                     // non-static is allowed here
        log = new StringBuilder("start");
    }

    @Test
    void firstIncrement() {
        counter++;
        log.append(">first");
        assertTrue(counter >= 1);
    }

    @Test
    void secondIncrement() {
        counter++;
        log.append(">second");
        assertTrue(counter >= 1);          // do not assert exact value: order is not guaranteed
    }

    @AfterAll
    void tearDownOnce() {
        assertEquals(2, counter);          // state was shared by both tests
        System.out.println("Shared log: " + log);
    }

    /**
     * LESSON 9 - @Tag: label tests and filter them.
     *
     * Maven:   mvn test -Dgroups=fast                    (include tag)
     *          mvn test -DexcludedGroups=slow            (exclude tag)
     *          mvn test -Dgroups="fast & !flaky"         (tag expression)
     * Gradle:  test { useJUnitPlatform { includeTags 'fast'; excludeTags 'slow' } }
     *
     * Tag names: no spaces, no ISO control chars, not  , ( ) & | !
     * Tags can go on classes and methods, and be combined into custom composed annotations.
     */
    @Tag("math")
    static
    class Lesson09_TagsTest {

        @Test
        @Tag("fast")
        void quickCheck() {
            assertEquals(6, new Calculator().multiply(2, 3));
        }

        @Test
        @Tag("slow")
        @Tag("integration")
        void slowerCheck() {
            assertEquals("done after 50ms", new SlowTask().run(50));
        }
    }
}
