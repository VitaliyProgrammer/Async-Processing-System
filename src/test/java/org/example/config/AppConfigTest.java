package org.example.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AppConfigTest {

    private final AppConfig config = new AppConfig();

    @Test
    void loadsValuesFromApplicationProperties() {
        assertEquals(50, config.getQueueCapacity());
        assertEquals(2, config.getWorkerPoolSize());
        assertEquals(4, config.getProcessingPoolSize());
        assertEquals(5, config.getShutdownTimeoutSeconds());
        assertEquals(3, config.getRetryMaxAttempts());
        assertEquals(50, config.getRetryDelayMillis());
        assertEquals(5, config.getTaskCount());
        assertEquals(50, config.getProcessingStageDelayMillis());
        assertEquals(8080, config.getServerPort());
        assertEquals("data/tasks.db", config.getDbPath());
    }

    @Test
    void jdbcUrlIncludesDbPathAndBusyTimeout() {
        assertEquals("jdbc:sqlite:data/tasks.db?busy_timeout=5000", config.getJdbcUrl());
    }
}
