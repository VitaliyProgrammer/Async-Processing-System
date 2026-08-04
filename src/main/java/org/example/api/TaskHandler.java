package org.example.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.api.dto.CreateTaskRequest;
import org.example.api.dto.TaskResponse;
import org.example.repository.TaskRecord;
import org.example.repository.TaskRepository;
import org.example.service.TaskSubmissionService;

public class TaskHandler implements HttpHandler {

    private static final String BASE_PATH = "/tasks";

    private final TaskSubmissionService submissionService;
    private final TaskRepository repository;

    public TaskHandler(TaskSubmissionService submissionService, TaskRepository repository) {
        this.submissionService = submissionService;
        this.repository = repository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if ("POST".equals(method) && BASE_PATH.equals(path)) {
                handleCreate(exchange);
            } else if ("GET".equals(method) && BASE_PATH.equals(path)) {
                handleList(exchange);
            } else if ("GET".equals(method) && path.startsWith(BASE_PATH + "/")) {
                handleGet(exchange, path.substring((BASE_PATH + "/").length()));
            } else {
                JsonSupport.sendError(exchange, 405, "method not allowed");
            }
        } finally {
            exchange.close();
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {

        CreateTaskRequest request;
        try {
            request = JsonSupport.readBody(exchange, CreateTaskRequest.class);
        } catch (RuntimeException exception) {
            // Gson throws different unchecked exception types depending on where
            // parsing fails - JsonSyntaxException for structural/type mismatches,
            // JsonIOException for low-level IO issues, even a raw
            // NumberFormatException for an invalid unicode escape sequence - so
            // catching the common RuntimeException here is the only reliable way
            // to turn any of them into a 400 instead of leaving the exchange
            // without a response
            JsonSupport.sendError(exchange, 400, "malformed JSON body");
            return;
        }

        if (request == null || request.payload() == null || request.payload().isBlank()) {
            JsonSupport.sendError(exchange, 400, "payload must not be blank");
            return;
        }

        String taskId = submissionService.submit(request.payload());

        JsonSupport.sendJson(exchange, 202, Map.of("taskId", taskId));
    }

    private void handleList(HttpExchange exchange) throws IOException {

        List<TaskResponse> tasks = repository.findAll().stream()
                .map(TaskResponse::from)
                .toList();

        JsonSupport.sendJson(exchange, 200, tasks);
    }

    private void handleGet(HttpExchange exchange, String taskId) throws IOException {

        if (taskId.isBlank()) {
            JsonSupport.sendError(exchange, 400, "taskId must not be blank");
            return;
        }

        Optional<TaskRecord> record = repository.findById(taskId);

        if (record.isEmpty()) {
            JsonSupport.sendError(exchange, 404, "task not found: " + taskId);
            return;
        }

        JsonSupport.sendJson(exchange, 200, TaskResponse.from(record.get()));
    }
}
