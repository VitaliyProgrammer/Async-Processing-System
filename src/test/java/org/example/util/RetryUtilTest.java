package org.example.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class RetryUtilTest {

    @Test
    void succeedsOnFirstAttemptWithoutRetrying() {
        AtomicInteger attempts = new AtomicInteger();

        RetryUtil.executeWithRetry(attempts::incrementAndGet, 3, 1);

        assertEquals(1, attempts.get());
    }

    @Test
    void retriesUntilActionSucceeds() {
        AtomicInteger attempts = new AtomicInteger();

        Runnable flakyAction = () -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RuntimeException("not yet");
            }
        };

        RetryUtil.executeWithRetry(flakyAction, 5, 1);

        assertEquals(3, attempts.get());
    }

    @Test
    void throwsAfterExhaustingAllAttempts() {
        AtomicInteger attempts = new AtomicInteger();

        Runnable alwaysFails = () -> {
            attempts.incrementAndGet();
            throw new RuntimeException("always fails");
        };

        assertThrows(RuntimeException.class, () -> RetryUtil.executeWithRetry(alwaysFails, 3, 1));
        assertEquals(3, attempts.get());
    }
}
