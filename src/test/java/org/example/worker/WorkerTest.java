package org.example.worker;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;
import org.example.metrics.Metrics;
import org.example.model.Result;
import org.example.model.Task;
import org.example.queue.TaskQueue;
import org.example.repository.TaskRepository;
import org.example.service.ProcessingService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class WorkerTest {

    private final TaskQueue queue = new TaskQueue(10);
    private final ProcessingService service = mock(ProcessingService.class);
    private final TaskRepository repository = mock(TaskRepository.class);
    private final Metrics metrics = mock(Metrics.class);

    private Thread workerThread;

    @AfterEach
    void tearDown() {
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }

    @Test
    void marksTaskAsSuccessAndIncrementsProcessedCounter() {
        Task task = new Task("task-1", "payload");
        Result.Success success = new Result.Success("task-1", "processed");
        when(service.process(task)).thenReturn(CompletableFuture.completedFuture(success));

        queue.submit(task);
        startWorker();

        verify(repository, timeout(1000)).markSuccess("task-1", "processed");
        verify(metrics, timeout(1000)).incrementProcessed();
    }

    @Test
    void marksTaskAsFailureAndIncrementsFailedCounter() {
        Task task = new Task("task-1", "payload");
        Result.Failure failure = new Result.Failure("task-1", "boom");
        when(service.process(task)).thenReturn(CompletableFuture.completedFuture(failure));

        queue.submit(task);
        startWorker();

        verify(repository, timeout(1000)).markFailure("task-1", "boom");
        verify(metrics, timeout(1000)).incrementFailed();
    }

    // On shutdown, the worker thread gets interrupted while waiting on the
    // queue - it should just stop, not blow up.
    @Test
    void stopsGracefullyWhenInterruptedWhileWaitingForATask() throws InterruptedException {
        startWorker();
        Thread.sleep(50); // let the thread enter the blocking take() call

        workerThread.interrupt();
        workerThread.join(1000);

        assertFalse(workerThread.isAlive());
    }

    private void startWorker() {
        workerThread = new Thread(new Worker(queue, service, repository, metrics));
        workerThread.start();
    }
}
