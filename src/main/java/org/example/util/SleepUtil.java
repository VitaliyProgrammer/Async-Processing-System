package org.example.util;

import java.util.concurrent.TimeUnit;

public final class SleepUtil {

    public SleepUtil() {
    }

    public static void sleep(long millis) {
        try {
            TimeUnit.MILLISECONDS.sleep(millis);
        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();
            throw new IllegalStateException("Thread interrupted during sleep!", exception);
        }
    }
}
