package org.example.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.Map;
import org.example.metrics.Metrics;
import org.example.queue.TaskQueue;

public class MetricsHandler implements HttpHandler {

    private final TaskQueue queue;
    private final Metrics metrics;

    public MetricsHandler(TaskQueue queue, Metrics metrics) {
        this.queue = queue;
        this.metrics = metrics;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            Map<String, Long> body = Map.of(
                    "queueDepth", (long) queue.size(),
                    "processed", metrics.getProcessed(),
                    "failed", metrics.getFailed());

            JsonSupport.sendJson(exchange, 200, body);
        } finally {
            exchange.close();
        }
    }
}
