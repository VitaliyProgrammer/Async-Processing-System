package org.example.metrics;

import java.util.concurrent.atomic.AtomicLong;

public class Metrics {

    private final AtomicLong processed = new AtomicLong();
    private final AtomicLong failed = new AtomicLong();

    public void incrementProcessed() {
        processed.incrementAndGet();
    }

    public void incrementFailed() {
        failed.incrementAndGet();
    }

    public long getProcessed() {
        return processed.get();
    }

    public long getFailed() {
        return failed.get();
    }
}
