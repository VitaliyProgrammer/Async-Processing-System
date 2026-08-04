package org.example.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class AppConfig {

    private static final String CONFIG_FILE = "application.properties";

    private final int queueCapacity;
    private final int workerPoolSize;
    private final int processingPoolSize;
    private final int shutdownTimeoutSeconds;
    private final int retryMaxAttempts;
    private final long retryDelayMillis;
    private final int taskCount;
    private final long processingStageDelayMillis;
    private final int serverPort;
    private final String dbPath;
    private final long dbBusyTimeoutMillis;

    public AppConfig() {
        Properties properties = loadProperties();

        this.queueCapacity = getInt(properties, "queue.capacity", 50);
        this.workerPoolSize = getInt(properties, "pool.worker.size", 2);
        this.processingPoolSize = getInt(properties, "pool.processing.size", 4);
        this.shutdownTimeoutSeconds = getInt(properties, "executor.shutdownTimeoutSeconds", 5);
        this.retryMaxAttempts = getInt(properties, "retry.maxAttempts", 3);
        this.retryDelayMillis = getLong(properties, "retry.delayMillis", 50);
        this.taskCount = getInt(properties, "task.count", 5);
        this.processingStageDelayMillis = getLong(properties, "processing.stageDelayMillis", 50);
        this.serverPort = getInt(properties, "server.port", 8080);
        this.dbPath = properties.getProperty("db.path", "data/tasks.db").trim();
        this.dbBusyTimeoutMillis = getLong(properties, "db.busyTimeoutMillis", 5000);
    }

    private Properties loadProperties() {

        Properties properties = new Properties();

        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {

            if (input != null) {
                properties.load(input);
            }

        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load " + CONFIG_FILE, exception);
        }

        return properties;
    }

    private int getInt(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Integer.parseInt(value.trim()) : defaultValue;
    }

    private long getLong(Properties properties, String key, long defaultValue) {
        String value = properties.getProperty(key);
        return value != null ? Long.parseLong(value.trim()) : defaultValue;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public int getWorkerPoolSize() {
        return workerPoolSize;
    }

    public int getProcessingPoolSize() {
        return processingPoolSize;
    }

    public int getShutdownTimeoutSeconds() {
        return shutdownTimeoutSeconds;
    }

    public int getRetryMaxAttempts() {
        return retryMaxAttempts;
    }

    public long getRetryDelayMillis() {
        return retryDelayMillis;
    }

    public int getTaskCount() {
        return taskCount;
    }

    public long getProcessingStageDelayMillis() {
        return processingStageDelayMillis;
    }

    public int getServerPort() {
        return serverPort;
    }

    // SQLite accepts a JDBC URL with query params - busy_timeout tells it how
    // long to wait (instead of failing immediately) when another connection
    // is mid-write, which matters here since multiple workers share one file.
    public String getJdbcUrl() {
        return "jdbc:sqlite:" + dbPath + "?busy_timeout=" + dbBusyTimeoutMillis;
    }

    public String getDbPath() {
        return dbPath;
    }
}
