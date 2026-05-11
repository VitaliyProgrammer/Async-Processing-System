package org.example.executor;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ExecutorManager {

    ExecutorService workerExecutor = Executors.newFixedThreadPool(2);
    ExecutorService processingExecutor = Executors.newFixedThreadPool(4);


    public ExecutorService getWorkerExecutor() {
        return workerExecutor;
    }

    public ExecutorService getProcessingExecutor() {
        return processingExecutor;
    }

    public void shutdown() {

        shutdownGracefully(workerExecutor);
        shutdownGracefully(processingExecutor);
    }

    private void shutdownGracefully(ExecutorService executor) {

        executor.shutdown();

        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException exception) {

            executor.shutdownNow();

            Thread.currentThread().interrupt();

        }
    }
}
