package org.example.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.example.model.Result;
import org.junit.jupiter.api.Test;

class CacheServiceTest {

    private final Cache cache = new CacheService();

    @Test
    void putThenGetReturnsStoredResult() {
        Result.Success result = new Result.Success("task-1", "value");
        cache.put("task-1", result);

        assertEquals(result, cache.get("task-1"));
    }

    @Test
    void getReturnsNullForMissingKey() {
        assertNull(cache.get("missing"));
    }

    @Test
    void containsReflectsPresence() {
        assertFalse(cache.contains("task-1"));

        cache.put("task-1", new Result.Success("task-1", "value"));

        assertTrue(cache.contains("task-1"));
    }

    // Many threads ask for the same missing key at the same time - the
    // supplier that computes the value should still only run once.
    @Test
    void computeIfAbsentRunsSupplierOnlyOnceWhenCalledFromManyThreads() throws InterruptedException {
        AtomicInteger supplierCalls = new AtomicInteger();
        int threadCount = 10;
        CountDownLatch done = new CountDownLatch(threadCount);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    cache.computeIfAbsent("shared", () -> {
                        supplierCalls.incrementAndGet();
                        return new Result.Success("shared", "computed");
                    });
                    done.countDown();
                });
            }

            done.await();
        } finally {
            executor.shutdown();
        }

        assertEquals(1, supplierCalls.get());
    }
}
