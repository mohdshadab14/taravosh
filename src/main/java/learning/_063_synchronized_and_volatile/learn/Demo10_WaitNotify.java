package learning._063_synchronized_and_volatile.learn;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * DEMO 10 - wait / notify / notifyAll: threads cooperating through a monitor.
 *
 * Rules:
 *  - wait(), notify(), notifyAll() may only be called while HOLDING the object's lock,
 *    otherwise IllegalMonitorStateException.
 *  - wait() RELEASES the lock and sleeps; when woken it must RE-ACQUIRE the lock before returning.
 *  - ALWAYS call wait() in a WHILE loop that re-checks the condition (spurious wakeups, and another
 *    thread may have changed the state before you got the lock back). Never "if".
 *  - Prefer notifyAll() unless you are certain only one waiter can make progress.
 */
public class Demo10_WaitNotify {

    /** Bounded blocking buffer: put() waits while full, take() waits while empty. */
    static class Buffer<T> {
        private final Queue<T> items = new ArrayDeque<>();
        private final int capacity;

        Buffer(int capacity) { this.capacity = capacity; }

        synchronized void put(T item) throws InterruptedException {
            while (items.size() == capacity) {        // WHILE, not if
                wait();                               // releases the lock while waiting
            }
            items.add(item);
            notifyAll();                              // wake consumers (and other producers)
        }

        synchronized T take() throws InterruptedException {
            while (items.isEmpty()) {
                wait();
            }
            T item = items.remove();
            notifyAll();                              // wake producers waiting for free space
            return item;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ThreadUtil.section("wait() without holding the lock");
        Object monitor = new Object();
        try {
            monitor.wait();
        } catch (IllegalMonitorStateException e) {
            System.out.println("IllegalMonitorStateException, as expected: " + e.getMessage());
        }

        ThreadUtil.section("Producer / consumer with a buffer of capacity 3");
        Buffer<Integer> buffer = new Buffer<>(3);
        final int count = 20;
        List<Integer> consumed = Collections.synchronizedList(new ArrayList<>());

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= count; i++) buffer.put(i);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= count; i++) {
                    consumed.add(buffer.take());
                    if (i % 5 == 0) ThreadUtil.sleep(5);    // consumer is slower sometimes: producer must wait
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("consumed in order: " + consumed);
        System.out.println("items consumed: " + consumed.size() + " (expected " + count + ")");
    }
}
