package org.example.runner;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.example.api.HttpApiServer;
import org.example.cache.Cache;
import org.example.cache.CacheService;
import org.example.config.AppConfig;
import org.example.event.Event;
import org.example.event.EventManager;
import org.example.event.LoggingEventListener;
import org.example.executor.ExecutorManager;
import org.example.metrics.Metrics;
import org.example.producer.RequestProducer;
import org.example.queue.TaskQueue;
import org.example.repository.SqliteTaskRepository;
import org.example.repository.TaskRepository;
import org.example.service.ProcessingService;
import org.example.service.TaskSubmissionService;
import org.example.worker.Worker;

@Slf4j
public class ApplicationRunner {

    public void run() {

        AppConfig config = new AppConfig();

        ExecutorManager executorManager = new ExecutorManager(
                config.getWorkerPoolSize(),
                config.getProcessingPoolSize(),
                config.getShutdownTimeoutSeconds());

        ExecutorService workerExecutor = executorManager.getWorkerExecutor();
        ExecutorService processingExecutor = executorManager.getProcessingExecutor();

        TaskQueue queue = new TaskQueue(config.getQueueCapacity());
        Cache cache = new CacheService();
        TaskRepository repository = new SqliteTaskRepository(config.getJdbcUrl(), config.getDbPath());
        Metrics metrics = new Metrics();

        EventManager eventManager = new EventManager(
                processingExecutor, config.getRetryMaxAttempts(), config.getRetryDelayMillis());
        eventManager.registration(new LoggingEventListener());

        ProcessingService service = new ProcessingService(
                processingExecutor, cache, config.getProcessingStageDelayMillis());

        TaskSubmissionService submissionService = new TaskSubmissionService(queue, repository);

        // Workers run for the lifetime of the service, not just for one batch -
        // they keep consuming whatever the HTTP API (or the demo producer) queues.
        for (int i = 0; i < config.getWorkerPoolSize(); i++) {
            workerExecutor.submit(new Worker(queue, service, repository, metrics));
        }

        eventManager.publish(new Event("SYSTEM_START", "Runner"));

        RequestProducer producer = new RequestProducer(submissionService, config.getTaskCount());
        producer.produce();

        eventManager.publish(new Event("SYSTEM_SUBMITTED", "Runner"));

        HttpApiServer apiServer = new HttpApiServer(
                config.getServerPort(), submissionService, repository, queue, metrics);
        apiServer.start();

        CountDownLatch shutdownLatch = new CountDownLatch(1);

        // Triggered by Ctrl+C, `docker stop` (SIGTERM), or System.exit - this is
        // the only place that shuts things down, so there is one clear owner
        // of the shutdown sequence instead of it being spread across callers.
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutdown signal received, stopping gracefully...");
            eventManager.publish(new Event("SYSTEM_SHUTDOWN", "Runner"));
            apiServer.stop();
            executorManager.shutdown();
            shutdownLatch.countDown();
        }));

        log.info("System started - waiting for requests on port {}", config.getServerPort());

        try {
            shutdownLatch.await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }

        log.info("System finished execution!");
    }
}
