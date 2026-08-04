package org.example.worker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.example.cache.Cache;
import org.example.cache.CacheService;
import org.example.metrics.Metrics;
import org.example.queue.TaskQueue;
import org.example.repository.SqliteTaskRepository;
import org.example.repository.TaskRepository;
import org.example.service.ProcessingService;
import org.example.service.TaskSubmissionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class WorkerConcurrencyTest {

    @TempDir
    Path tempDir;

    private static final int TASK_COUNT = 50;
    private static final int PRODUCER_THREADS = 5;
    private static final int WORKER_THREADS = 3;

    @Test
    void allTasksSubmittedConcurrentlyGetProcessed() throws InterruptedException {
        String dbPath = tempDir.resolve("test.db").toString();
        TaskRepository repository = new SqliteTaskRepository("jdbc:sqlite:" + dbPath + "?busy_timeout=5000", dbPath);
        TaskQueue queue = new TaskQueue(TASK_COUNT);
        Cache cache = new CacheService();
        Metrics metrics = new Metrics();

        ExecutorService processingExecutor = Executors.newFixedThreadPool(WORKER_THREADS);
        ProcessingService processingService = new ProcessingService(processingExecutor, cache, 1);
        TaskSubmissionService submissionService = new TaskSubmissionService(queue, repository);

        ExecutorService workers = Executors.newFixedThreadPool(WORKER_THREADS);
        ExecutorService producers = Executors.newFixedThreadPool(PRODUCER_THREADS);
        try {
            for (int i = 0; i < WORKER_THREADS; i++) {
                workers.submit(new Worker(queue, processingService, repository, metrics));
            }

            for (int i = 0; i < TASK_COUNT; i++) {
                producers.submit(() -> {
                    submissionService.submit("payload");
                });
            }

            waitUntilAllProcessed(metrics);

            assertEquals(TASK_COUNT, repository.findAll().size());
            assertEquals(TASK_COUNT, metrics.getProcessed());
        } finally {
            producers.shutdownNow();
            workers.shutdownNow();
            processingExecutor.shutdownNow();
        }
    }

    // Keep checking the shared counter instead of guessing a sleep duration -
    // that way the test doesn't depend on how fast the machine running it is.
    private void waitUntilAllProcessed(Metrics metrics) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 10_000;

        while (metrics.getProcessed() < TASK_COUNT && System.currentTimeMillis() < deadline) {
            Thread.sleep(20);
        }

        assertTrue(metrics.getProcessed() >= TASK_COUNT, "not all tasks were processed within 10 seconds");
    }
}
