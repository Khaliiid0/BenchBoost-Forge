package io.github.khaliiid0.benchboost.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class CoalescingUpdateQueueTest {
    @Test
    void keepsOnlyNewestTaskForSameIdentity() {
        CoalescingUpdateQueue<Object> queue = new CoalescingUpdateQueue<>();
        Object key = new Object();
        AtomicInteger value = new AtomicInteger();

        queue.put(key, () -> value.set(1));
        queue.put(key, () -> value.set(2));
        queue.drain(error -> { throw new AssertionError(error); });

        assertEquals(2, value.get());
        assertEquals(0, queue.size());
    }

    @Test
    void leavesReentrantUpdatesForNextDrain() {
        CoalescingUpdateQueue<Object> queue = new CoalescingUpdateQueue<>();
        Object first = new Object();
        Object second = new Object();
        List<String> order = new ArrayList<>();

        queue.put(first, () -> {
            order.add("first");
            queue.put(second, () -> order.add("second"));
        });

        queue.drain(error -> { throw new AssertionError(error); });
        assertEquals(List.of("first"), order);
        assertEquals(1, queue.size());

        queue.drain(error -> { throw new AssertionError(error); });
        assertEquals(List.of("first", "second"), order);
    }

    @Test
    void isolatesFailuresAndRunsRemainingTasks() {
        CoalescingUpdateQueue<Object> queue = new CoalescingUpdateQueue<>();
        RuntimeException expected = new RuntimeException("broken recipe");
        AtomicReference<Throwable> captured = new AtomicReference<>();
        AtomicInteger successfulTasks = new AtomicInteger();

        queue.put(new Object(), () -> { throw expected; });
        queue.put(new Object(), successfulTasks::incrementAndGet);
        queue.drain(captured::set);

        assertSame(expected, captured.get());
        assertEquals(1, successfulTasks.get());
    }

    @Test
    void clearDropsPendingWork() {
        CoalescingUpdateQueue<Object> queue = new CoalescingUpdateQueue<>();
        AtomicInteger runs = new AtomicInteger();
        queue.put(new Object(), runs::incrementAndGet);

        queue.clear();
        queue.drain(error -> { throw new AssertionError(error); });

        assertEquals(0, runs.get());
        assertEquals(0, queue.size());
    }
}
