package org.example.queue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.example.model.Task;
import org.junit.jupiter.api.Test;

class
TaskQueueTest {

    @Test
    void takeReturnsTasksInFifoOrder() {
        TaskQueue queue = new TaskQueue(10);
        Task first = new Task("1", "a");
        Task second = new Task("2", "b");

        queue.submit(first);
        queue.submit(second);

        assertEquals(first, queue.take());
        assertEquals(second, queue.take());
    }

    @Test
    void takeBlocksUntilATaskIsSubmitted() throws InterruptedException {
        TaskQueue queue = new TaskQueue(1);
        AtomicReference<Task> received = new AtomicReference<>();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);

        Thread consumer = new Thread(() -> {
            started.countDown();
            received.set(queue.take());
            finished.countDown();
        });
        consumer.start();

        assertTrue(started.await(1, TimeUnit.SECONDS));
        // nothing submitted yet - consumer must still be blocked in take()
        assertFalse(finished.await(100, TimeUnit.MILLISECONDS));

        Task task = new Task("1", "a");
        queue.submit(task);

        assertTrue(finished.await(1, TimeUnit.SECONDS));
        assertEquals(task, received.get());
    }

    @Test
    void submitBlocksWhenQueueIsFull() throws InterruptedException {
        TaskQueue queue = new TaskQueue(1);
        queue.submit(new Task("1", "a")); // fills the only slot

        CountDownLatch submitted = new CountDownLatch(1);
        Thread producer = new Thread(() -> {
            queue.submit(new Task("2", "b"));
            submitted.countDown();
        });
        producer.start();

        // the queue is full, so the producer must be blocked in submit()
        assertFalse(submitted.await(100, TimeUnit.MILLISECONDS));

        queue.take(); // frees a slot

        assertTrue(submitted.await(1, TimeUnit.SECONDS));
    }

    @Test
    void sizeReflectsCurrentTaskCount() {
        TaskQueue queue = new TaskQueue(10);

        assertEquals(0, queue.size());

        queue.submit(new Task("1", "a"));
        queue.submit(new Task("2", "b"));
        assertEquals(2, queue.size());

        queue.take();
        assertEquals(1, queue.size());
    }
}
