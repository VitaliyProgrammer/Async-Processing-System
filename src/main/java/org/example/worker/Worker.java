package org.example.worker;

import lombok.extern.slf4j.Slf4j;
import org.example.metrics.Metrics;
import org.example.model.Result;
import org.example.model.Task;
import org.example.queue.TaskQueue;
import org.example.repository.TaskRepository;
import org.example.service.ProcessingService;

@Slf4j
public class Worker implements Runnable {

    private final TaskQueue taskQueue;
    private final ProcessingService service;
    private final TaskRepository repository;
    private final Metrics metrics;

    public Worker(TaskQueue taskQueue, ProcessingService service, TaskRepository repository, Metrics metrics) {
        this.taskQueue = taskQueue;
        this.service = service;
        this.repository = repository;
        this.metrics = metrics;
    }

    // Runs until interrupted (i.e. for the lifetime of the service) - the
    // queue is now fed continuously via the HTTP API, not a fixed batch.
    @Override
    public void run() {

        while (!Thread.currentThread().isInterrupted()) {

            Task task;
            try {
                task = taskQueue.take();
            } catch (RuntimeException exception) {
                if (Thread.currentThread().isInterrupted()) {
                    break; // shutdown in progress, not a real failure
                }
                throw exception;
            }

            try {
                Result result = service.process(task).join();

                if (result instanceof Result.Failure failure) {
                    repository.markFailure(failure.taskId(), failure.errorMessage());
                    metrics.incrementFailed();
                    log.warn("{} task {} failed: {}", Thread.currentThread().getName(),
                            failure.taskId(), failure.errorMessage());
                } else if (result instanceof Result.Success success) {
                    repository.markSuccess(success.taskId(), success.value());
                    metrics.incrementProcessed();
                    log.info("{} result: {}", Thread.currentThread().getName(), result);
                }

            } catch (Exception exception) {
                log.error("{} failed task {}: {}", Thread.currentThread().getName(),
                        task.getTaskId(), exception.getMessage());
            }
        }
    }
}
