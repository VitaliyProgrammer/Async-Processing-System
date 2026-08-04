package org.example.api;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;
import org.example.metrics.Metrics;
import org.example.queue.TaskQueue;
import org.example.repository.TaskRepository;
import org.example.service.TaskSubmissionService;

@Slf4j
public class HttpApiServer {

    private final HttpServer server;
    private final ExecutorService httpExecutor;

    public HttpApiServer(int port, TaskSubmissionService submissionService, TaskRepository repository,
                          TaskQueue queue, Metrics metrics) {
        try {
            this.server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to bind HTTP server on port " + port, exception);
        }

        server.createContext("/tasks", new TaskHandler(submissionService, repository));
        server.createContext("/health", new HealthHandler());
        server.createContext("/metrics", new MetricsHandler(queue, metrics));

        this.httpExecutor = Executors.newFixedThreadPool(4);
        server.setExecutor(httpExecutor);
    }

    public void start() {
        server.start();
        log.info("HTTP API listening on port {}", getPort());
    }

    public void stop() {
        server.stop(0);
        httpExecutor.shutdown();
    }

    public int getPort() {
        return server.getAddress().getPort();
    }
}
