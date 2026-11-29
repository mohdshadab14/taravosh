package _063_synchronized_and_volatile.assignments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import learning._063_synchronized_and_volatile.assignment.HolderSingleton;
import learning._063_synchronized_and_volatile.assignment.LazySingleton;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for Assignment 5: LazySingleton (double-checked locking) and HolderSingleton. */
class Assignment05_SingletonsTest {

    @Test
    @DisplayName("LazySingleton: 32 threads get the SAME instance, constructor runs once")
    void lazySingleton() {
        Set<Object> seen = Collections.newSetFromMap(new ConcurrentHashMap<>());
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(32, () -> seen.add(LazySingleton.getInstance())));
        assertEquals(1, seen.size(), "all threads must see the same instance");
        assertEquals(1, LazySingleton.constructionCount(), "constructor must run exactly once");
        assertSame(LazySingleton.getInstance(), LazySingleton.getInstance());
    }

    @Test
    @DisplayName("HolderSingleton: 32 threads get the SAME instance, constructor runs once")
    void holderSingleton() {
        Set<Object> seen = Collections.newSetFromMap(new ConcurrentHashMap<>());
        assertTimeoutPreemptively(Duration.ofSeconds(20), () ->
                ConcurrencyTestSupport.runInParallel(32, () -> seen.add(HolderSingleton.getInstance())));
        assertEquals(1, seen.size());
        assertEquals(1, HolderSingleton.constructionCount());
        assertSame(HolderSingleton.getInstance(), HolderSingleton.getInstance());
    }

    @Test
    @DisplayName("LazySingleton: field is volatile and static (structure check)")
    void lazySingletonFieldIsVolatile() {
        boolean hasVolatileStaticField = false;
        for (java.lang.reflect.Field f : LazySingleton.class.getDeclaredFields()) {
            if (f.getType() == LazySingleton.class
                    && java.lang.reflect.Modifier.isVolatile(f.getModifiers())
                    && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                hasVolatileStaticField = true;
            }
        }
        assertTrue(hasVolatileStaticField,
                "double-checked locking needs a static volatile LazySingleton field (why? see README / Demo12)");
    }
}
