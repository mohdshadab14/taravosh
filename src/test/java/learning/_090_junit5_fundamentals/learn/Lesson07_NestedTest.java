package learning._090_junit5_fundamentals.learn;

import static org.junit.jupiter.api.Assertions.*;

import java.util.EmptyStackException;

import org.junit.jupiter.api.*;

/**
 * LESSON 7 - @Nested: group tests by STATE / scenario.
 *
 * - Nested classes must be non-static inner classes.
 * - Outer @BeforeEach runs BEFORE inner @BeforeEach (outer -> inner).
 * - Reads like a specification: "SimpleStack when new -> is empty".
 * - @BeforeAll/@AfterAll in nested classes need PER_CLASS lifecycle (inner classes cannot have static methods before Java 16).
 */
@DisplayName("A SimpleStack")
class Lesson07_NestedTest {

    SimpleStack<String> stack;

    @BeforeEach
    void createStack() {
        stack = new SimpleStack<>();       // runs for every test, including nested ones
    }

    @Test
    @DisplayName("rejects null")
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> stack.push(null));
    }

    @Nested
    @DisplayName("when new")
    class WhenNew {

        @Test
        @DisplayName("is empty")
        void isEmpty() {
            assertTrue(stack.isEmpty());
            assertEquals(0, stack.size());
        }

        @Test
        @DisplayName("throws EmptyStackException when popped")
        void popThrows() {
            assertThrows(EmptyStackException.class, stack::pop);
        }

        @Test
        @DisplayName("throws EmptyStackException when peeked")
        void peekThrows() {
            assertThrows(EmptyStackException.class, stack::peek);
        }
    }

    @Nested
    @DisplayName("after pushing an element")
    class AfterPushing {

        String element = "first";

        @BeforeEach
        void pushElement() {
            stack.push(element);           // outer @BeforeEach already created the stack
        }

        @Test
        @DisplayName("is no longer empty")
        void notEmpty() {
            assertFalse(stack.isEmpty());
            assertEquals(1, stack.size());
        }

        @Test
        @DisplayName("returns the element when popped and is empty again")
        void popReturnsElement() {
            assertEquals(element, stack.pop());
            assertTrue(stack.isEmpty());
        }

        @Test
        @DisplayName("returns the element when peeked but remains non-empty")
        void peekKeepsElement() {
            assertEquals(element, stack.peek());
            assertFalse(stack.isEmpty());
        }

        @Nested
        @DisplayName("and another element")
        class AndAnotherOne {

            @Test
            @DisplayName("pops in LIFO order")
            void lifo() {
                stack.push("second");
                assertEquals("second", stack.pop());
                assertEquals("first", stack.pop());
            }
        }
    }
}
