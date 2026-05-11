package org.example.worker.handle;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class WorkerHandler {

    private final Future<?> future;

    public WorkerHandler(Future<?> future) {
        this.future = future;
    }

    public void await() {

        try {
            future.get();
        } catch (ExecutionException exception) {

            throw new IllegalStateException("Work interrupted! " + exception);

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Work failed! " + exception);
        }
    }
}
