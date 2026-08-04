package org.example.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.example.metrics.Metrics;
import org.example.queue.TaskQueue;
import org.example.repository.SqliteTaskRepository;
import org.example.repository.TaskRepository;
import org.example.service.TaskSubmissionService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HttpApiServerIntegrationTest {

    @TempDir
    Path tempDir;

    private final Gson gson = new Gson();
    private final HttpClient client = HttpClient.newHttpClient();

    private HttpApiServer apiServer;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        String dbPath = tempDir.resolve("test.db").toString();
        TaskRepository repository = new SqliteTaskRepository("jdbc:sqlite:" + dbPath, dbPath);
        TaskQueue queue = new TaskQueue(10);
        TaskSubmissionService submissionService = new TaskSubmissionService(queue, repository);
        Metrics metrics = new Metrics();

        apiServer = new HttpApiServer(0, submissionService, repository, queue, metrics);
        apiServer.start();
        baseUrl = "http://localhost:" + apiServer.getPort();
    }

    @AfterEach
    void tearDown() {
        apiServer.stop();
    }

    @Test
    void healthEndpointReportsUp() throws Exception {
        HttpResponse<String> response = get("/health");

        assertEquals(200, response.statusCode());
        assertEquals("UP", gson.fromJson(response.body(), Map.class).get("status"));
    }

    @Test
    void postThenGetRoundTripsAPendingTask() throws Exception {
        HttpResponse<String> created = post("/tasks", Map.of("payload", "hello"));
        assertEquals(202, created.statusCode());

        String taskId = (String) gson.fromJson(created.body(), Map.class).get("taskId");
        assertTrue(taskId != null && !taskId.isBlank());

        HttpResponse<String> fetched = get("/tasks/" + taskId);
        assertEquals(200, fetched.statusCode());

        Map<?, ?> body = gson.fromJson(fetched.body(), Map.class);
        assertEquals(taskId, body.get("taskId"));
        assertEquals("PENDING", body.get("status"));
    }

    @Test
    void getUnknownTaskReturnsNotFound() throws Exception {
        HttpResponse<String> response = get("/tasks/does-not-exist");
        assertEquals(404, response.statusCode());
    }

    @Test
    void postWithBlankPayloadReturnsBadRequest() throws Exception {
        HttpResponse<String> response = post("/tasks", Map.of("payload", ""));
        assertEquals(400, response.statusCode());
    }

    @Test
    void postWithMalformedJsonReturnsBadRequest() throws Exception {
        HttpResponse<String> response = postRaw("/tasks", "{not valid json");
        assertEquals(400, response.statusCode());
    }

    @Test
    void listTasksReturnsEveryTaskEverSubmitted() throws Exception {
        post("/tasks", Map.of("payload", "a"));
        post("/tasks", Map.of("payload", "b"));

        HttpResponse<String> response = get("/tasks");
        assertEquals(200, response.statusCode());

        List<?> tasks = gson.fromJson(response.body(), List.class);
        assertEquals(2, tasks.size());
    }

    @Test
    void metricsReflectsQueueDepthAfterSubmission() throws Exception {
        post("/tasks", Map.of("payload", "a"));
        post("/tasks", Map.of("payload", "b"));

        HttpResponse<String> response = get("/metrics");
        assertEquals(200, response.statusCode());

        Map<?, ?> body = gson.fromJson(response.body(), Map.class);
        assertEquals(2.0, body.get("queueDepth"));
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, Object body) throws Exception {
        return postRaw(path, gson.toJson(body));
    }

    private HttpResponse<String> postRaw(String path, String rawBody) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .POST(HttpRequest.BodyPublishers.ofString(rawBody))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
