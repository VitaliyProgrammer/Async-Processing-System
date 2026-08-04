package org.example.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EventManagerTest {

    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        executor = Executors.newSingleThreadExecutor();
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    @Test
    void publishDispatchesEventToRegisteredListener() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Event> received = new AtomicReference<>();

        EventListener listener = event -> {
            received.set(event);
            latch.countDown();
        };

        EventManager manager = new EventManager(executor, 3, 10);
        manager.registration(listener);

        Event event = new Event("TEST", "source");
        manager.publish(event);

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(event, received.get());
    }

    @Test
    void unregisteredListenerDoesNotReceiveEvents() throws Exception {
        AtomicInteger callCount = new AtomicInteger();
        EventListener listener = event -> callCount.incrementAndGet();

        EventManager manager = new EventManager(executor, 3, 10);
        manager.registration(listener);
        manager.unRegistration(listener);

        manager.publish(new Event("TEST", "source"));

        // flush the executor's queue so any (unexpected) dispatch would have run
        executor.submit(() -> {}).get(1, TimeUnit.SECONDS);

        assertEquals(0, callCount.get());
    }

    @Test
    void listenerIsRetriedUntilItSucceeds() throws InterruptedException {
        AtomicInteger attempts = new AtomicInteger();
        CountDownLatch latch = new CountDownLatch(1);

        EventListener listener = event -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RuntimeException("boom");
            }
            latch.countDown();
        };

        EventManager manager = new EventManager(executor, 3, 5);
        manager.registration(listener);
        manager.publish(new Event("TEST", "source"));

        assertTrue(latch.await(1, TimeUnit.SECONDS));
        assertEquals(3, attempts.get());
    }
}
