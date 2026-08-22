package io.github.khaliiid0.benchboost.util;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Identity-keyed queue which retains only the newest task for a key.
 * Tasks queued while a drain is running are deliberately left for the next drain.
 */
public final class CoalescingUpdateQueue<K> {
    private final Map<K, Runnable> pending = new IdentityHashMap<>();

    public synchronized void put(K key, Runnable task) {
        pending.put(Objects.requireNonNull(key, "key"), Objects.requireNonNull(task, "task"));
    }

    public synchronized int size() {
        return pending.size();
    }

    public synchronized void clear() {
        pending.clear();
    }

    public void drain(Consumer<? super RuntimeException> failureHandler) {
        Objects.requireNonNull(failureHandler, "failureHandler");

        final List<Runnable> snapshot;
        synchronized (this) {
            snapshot = new ArrayList<>(pending.values());
            pending.clear();
        }

        for (Runnable task : snapshot) {
            try {
                task.run();
            }
            catch (RuntimeException error) {
                failureHandler.accept(error);
            }
        }
    }
}
