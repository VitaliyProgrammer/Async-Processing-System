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

    private final long stageDelayMillis;

    public ProcessingService(ExecutorService executor, Cache cache, long stageDelayMillis) {
        this.executor = executor;
        this.cache = cache;
        this.stageDelayMillis = stageDelayMillis;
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

                // Runs only on the success path - buildResult() never returns
                // a Failure, so we only need to cache Success results here.
                .whenComplete((result, exception) -> {
                    if (exception == null && result instanceof Result.Success success) {

                        cache.put(task.getTaskId(), success);
                    }
                })

                // Runs only if an earlier stage threw - turns the exception into
                // a Result.Failure instead of letting the future complete exceptionally.
                .exceptionally(exception -> handleError(task, exception));
    }

    private Result buildResult(Task task) {

        return new Result.Success(task.getTaskId(), "processed: " + task.getPayload());
    }

    private Task transform(Task task) {

        sleep(stageDelayMillis);
        return new Task(task.getTaskId(), task.getPayload().toUpperCase());
    }

    private Task enrich(Task task) {

        sleep(stageDelayMillis);
        return new Task(task.getTaskId(), task.getPayload() + " - enriched");
    }

    private Result handleError(Task task, Throwable execution) {

        return new Result.Failure(task.getTaskId(), execution.getMessage());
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
