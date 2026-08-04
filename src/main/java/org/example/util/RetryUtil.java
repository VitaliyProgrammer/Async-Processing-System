package org.example.util;

public final class RetryUtil {

    public RetryUtil() {
    }

    public static void executeWithRetry(Runnable action, int maxAttempts, long delayMillis) {

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {

            try {
                action.run();
                return;
            } catch (Exception exception) {

                if (attempt == maxAttempts) {

                    throw exception;
                }
                SleepUtil.sleep(delayMillis);
            }
        }

    }
}
