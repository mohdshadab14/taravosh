package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * LESSON 12 - Extension model (replaces JUnit 4 @RunWith and @Rule).
 *
 * Register extensions:
 *   @ExtendWith(MyExtension.class)       declarative (class or method level)
 *   @RegisterExtension static MyExt ext  programmatic, lets you configure the instance
 *   ServiceLoader auto-detection         (junit.jupiter.extensions.autodetection.enabled=true)
 *
 * Well-known extensions: MockitoExtension (mocks), SpringExtension (Spring context),
 * @TempDir support, parameter resolvers, conditions (ExecutionCondition), TestWatcher.
 * See TimingExtension.java for the code.
 */
@ExtendWith(TimingExtension.class)
class Lesson12_ExtensionTest {

    @Test
    void measuredTest() {
        assertEquals("done after 30ms", new SlowTask().run(30));
    }

    @Test
    void anotherMeasuredTest() {
        assertEquals(3628800L, new Calculator().factorial(10));
    }
}
