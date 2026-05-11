package org.example.service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import org.example.cache.Cache;
import org.example.model.Result;
import org.example.model.Task;

public class ProcessingService {

    private final ExecutorService executor;

    private final Cache cache;

    public ProcessingService(ExecutorService executor, Cache cache) {
        this.executor = executor;
        this.cache = cache;
    }

    public CompletableFuture<Result> process(Task task) {

        Result cachedResult = cache.get(task.getTaskId());

        if (cachedResult != null) {
            return CompletableFuture.completedFuture(cachedResult);
        }

        return CompletableFuture
                .supplyAsync(() -> enrich(task), executor)

                .thenApplyAsync(this::transform, executor)

                .thenApply(this::buildResult)

                .whenComplete((result, exception) -> {
                    if (exception == null && result != null) {

                        cache.put(task.getTaskId(), result);
                    }
                })

                .exceptionally(exception -> handleError(task, exception));
    }

    private Result buildResult(Task task) {

        return new Result(task.getTaskId(), "processed: " + task.getPayload());
    }

    private Task transform(Task task) {

        sleep(50);
        return new Task(task.getTaskId(), task.getPayload().toUpperCase());
    }

    private Task enrich(Task task) {

        sleep(50);
        return new Task(task.getTaskId(), task.getPayload() + " - enriched");
    }

    private Result handleError(Task task, Throwable execution) {

        return new Result(task.getTaskId(), "FAILED: " + execution.getMessage());
    }

    private void sleep(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during processing" + exception);
        }
    }
}
