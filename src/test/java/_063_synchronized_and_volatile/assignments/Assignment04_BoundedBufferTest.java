package _063_synchronized_and_volatile.assignments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import learning._063_synchronized_and_volatile.assignment.BoundedBuffer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for Assignment 4: BoundedBuffer (wait/notifyAll). */
class Assignment04_BoundedBufferTest {

    @Test
    @DisplayName("FIFO order and size")
    void fifoAndSize() throws Exception {
        BoundedBuffer<String> b = new BoundedBuffer<>(3);
        b.put("a");
        b.put("b");
        assertEquals(2, b.size());
        assertEquals("a", b.take());
        assertEquals("b", b.take());
        assertEquals(0, b.size());
    }

    @Test
    @DisplayName("argument validation")
    void validation() {
        assertThrows(IllegalArgumentException.class, () -> new BoundedBuffer<String>(0));
        BoundedBuffer<String> b = new BoundedBuffer<>(1);
        assertThrows(IllegalArgumentException.class, () -> b.put(null));
    }

    @Test
    @DisplayName("take() blocks on an empty buffer until an item arrives")
    void takeBlocksWhenEmpty() throws Exception {
        BoundedBuffer<Integer> b = new BoundedBuffer<>(2);
        AtomicBoolean got = new AtomicBoolean();
        Thread consumer = ConcurrencyTestSupport.startThread(() -> {
            try { b.take(); got.set(true); } catch (InterruptedException ignored) { }
        });
        Thread.sleep(300);
        assertFalse(got.get(), "take() must block while the buffer is empty");
        b.put(1);
        consumer.join(2_000);
        assertTrue(got.get(), "take() must wake up after put()");
    }

    @Test
    @DisplayName("put() blocks on a full buffer until space is available")
    void putBlocksWhenFull() throws Exception {
        BoundedBuffer<Integer> b = new BoundedBuffer<>(1);
        b.put(1);
        AtomicBoolean done = new AtomicBoolean();
        Thread producer = ConcurrencyTestSupport.startThread(() -> {
            try { b.put(2); done.set(true); } catch (InterruptedException ignored) { }
        });
        Thread.sleep(300);
        assertFalse(done.get(), "put() must block while the buffer is full");
        assertEquals(1, b.take());
        producer.join(2_000);
        assertTrue(done.get(), "put() must wake up after take()");
        assertEquals(2, b.take());
    }

    @Test
    @DisplayName("3 producers x 3 consumers: every item is consumed exactly once")
    void producersAndConsumers() {
        BoundedBuffer<Integer> b = new BoundedBuffer<>(4);
        final int producers = 3, perProducer = 2_000;
        List<Integer> consumed = Collections.synchronizedList(new ArrayList<>());
        AtomicInteger producerId = new AtomicInteger();
        AtomicInteger consumerCount = new AtomicInteger();

        assertTimeoutPreemptively(Duration.ofSeconds(30), () -> {
            Thread[] cs = new Thread[3];
            for (int i = 0; i < cs.length; i++) {
                cs[i] = ConcurrencyTestSupport.startThread(() -> {
                    try {
                        while (consumerCount.getAndIncrement() < producers * perProducer) {
                            consumed.add(b.take());
                        }
                    } catch (InterruptedException ignored) { }
                });
            }
            ConcurrencyTestSupport.runInParallel(producers, () -> {
                int base = producerId.getAndIncrement() * perProducer;
                try {
                    for (int i = 0; i < perProducer; i++) b.put(base + i);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            for (Thread c : cs) c.join();
        });

        assertEquals(producers * perProducer, consumed.size());
        assertEquals(producers * perProducer, consumed.stream().distinct().count(), "no duplicates");
        assertEquals(0, b.size());
    }
}
