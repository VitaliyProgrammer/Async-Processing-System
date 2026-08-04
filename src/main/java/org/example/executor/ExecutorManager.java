package org.example.executor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ExecutorManager {

    private final ExecutorService workerExecutor;
    private final ExecutorService processingExecutor;
    private final int shutdownTimeoutSeconds;

    public ExecutorManager(int workerPoolSize, int processingPoolSize, int shutdownTimeoutSeconds) {
        this.workerExecutor = Executors.newFixedThreadPool(workerPoolSize);
        this.processingExecutor = Executors.newFixedThreadPool(processingPoolSize);
        this.shutdownTimeoutSeconds = shutdownTimeoutSeconds;
    }

    public ExecutorService getWorkerExecutor() {
        return workerExecutor;
    }

    public ExecutorService getProcessingExecutor() {
        return processingExecutor;
    }

    // The only place that shuts executors down - callers must not call
    // executor.shutdown() themselves, otherwise this awaitTermination/
    // shutdownNow fallback below would never get a chance to run.
    public void shutdown() {

        shutdownGracefully(workerExecutor);
        shutdownGracefully(processingExecutor);
    }

    private void shutdownGracefully(ExecutorService executor) {

        executor.shutdown();

        try {
            if (!executor.awaitTermination(shutdownTimeoutSeconds, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException exception) {

            executor.shutdownNow();

            Thread.currentThread().interrupt();

        }
    }
}
