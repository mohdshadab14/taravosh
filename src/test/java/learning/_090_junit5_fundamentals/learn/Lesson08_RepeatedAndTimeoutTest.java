package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * LESSON 8 - Repetition and time limits.
 *
 * @RepeatedTest(n)        run the same test n times (flaky-test hunting, randomised inputs).
 * RepetitionInfo          optional parameter: current / total repetition.
 * @Timeout                declarative limit; default unit is SECONDS. Can be on a method, a class, or a lifecycle method.
 * assertTimeout           limit for a block; runs in the SAME thread, fails only after the block ends.
 * assertTimeoutPreemptively  runs in ANOTHER thread and aborts the block when the time is exceeded.
 *                         (Careful: thread-locals / transactions do not carry over to the other thread.)
 */
class Lesson08_RepeatedAndTimeoutTest {

    private final SlowTask slow = new SlowTask();

    @RepeatedTest(3)
    void repeatsThreeTimes(RepetitionInfo info) {
        assertTrue(info.getCurrentRepetition() >= 1);
        assertEquals(3, info.getTotalRepetitions());
    }

    @RepeatedTest(value = 2, name = "{displayName} {currentRepetition}/{totalRepetitions}")
    void customRepetitionName() {
        assertEquals(24, new Calculator().factorial(4));
    }

    @Test
    @Timeout(value = 500, unit = TimeUnit.MILLISECONDS)
    void finishesWithinHalfASecond() {
        assertEquals("done after 20ms", slow.run(20));
    }

    @Test
    void assertTimeoutPasses() {
        String result = assertTimeout(Duration.ofSeconds(1), () -> slow.run(10));
        assertEquals("done after 10ms", result);
    }

    @Test
    void assertTimeoutPreemptivelyAbortsSlowCode() {
        // The block would take 2 s; it is aborted after 100 ms and the assertion fails.
        // We EXPECT that failure here, proving the timeout works.
        assertThrows(org.opentest4j.AssertionFailedError.class,
                () -> assertTimeoutPreemptively(Duration.ofMillis(100), () -> slow.run(2000)));
    }
}
