package learning._063_synchronized_and_volatile.assignment;

/**
 * ASSIGNMENT 4 - Blocking bounded buffer with synchronized + wait/notifyAll.
 * ------------------------------------------------------------
 *  - put(item):  blocks while the buffer is FULL, then adds the item
 *  - take():     blocks while the buffer is EMPTY, then removes and returns the OLDEST item (FIFO)
 *  - size():     current number of items (must be synchronized too)
 *  - capacity must be > 0 (IllegalArgumentException), item must not be null (IllegalArgumentException)
 *
 * Rules: wait() in a WHILE loop, notifyAll() after every state change, all state guarded by one lock,
 *        propagate InterruptedException (declared in the signature).
 *
 * Tests: Assignment04_BoundedBufferTest
 */
public class BoundedBuffer<T> {

    // TODO: backing storage (e.g. java.util.ArrayDeque<T>) and the capacity

    public BoundedBuffer(int capacity) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public void put(T item) throws InterruptedException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public T take() throws InterruptedException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    public int size() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
