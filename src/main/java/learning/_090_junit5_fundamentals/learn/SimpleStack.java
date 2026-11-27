package learning._090_junit5_fundamentals.learn;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EmptyStackException;

/** Classic example for @Nested tests: behaviour changes with state (empty / non-empty). */
public class SimpleStack<T> {
    private final Deque<T> items = new ArrayDeque<>();

    public void push(T item) {
        if (item == null) throw new IllegalArgumentException("null not allowed");
        items.push(item);
    }

    public T pop() {
        if (items.isEmpty()) throw new EmptyStackException();
        return items.pop();
    }

    public T peek() {
        if (items.isEmpty()) throw new EmptyStackException();
        return items.peek();
    }

    public boolean isEmpty() { return items.isEmpty(); }
    public int size()        { return items.size(); }
}
