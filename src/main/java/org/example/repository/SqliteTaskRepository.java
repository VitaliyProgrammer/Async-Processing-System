package org.example.repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.example.model.Task;

public class SqliteTaskRepository implements TaskRepository {

    private final String jdbcUrl;

    public SqliteTaskRepository(String jdbcUrl, String dbPath) {
        this.jdbcUrl = jdbcUrl;
        createParentDirectory(dbPath);
        createSchema();
    }

    private void createParentDirectory(String dbPath) {
        Path parent = Path.of(dbPath).toAbsolutePath().getParent();
        if (parent == null) {
            return;
        }
        try {
            Files.createDirectories(parent);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to create directory for " + dbPath, exception);
        }
    }

    private void createSchema() {

        String sql = """
                CREATE TABLE IF NOT EXISTS tasks (
                    task_id TEXT PRIMARY KEY,
                    payload TEXT NOT NULL,
                    status TEXT NOT NULL,
                    result TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """;

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to initialize schema", exception);
        }
    }

    @Override
    public void save(Task task) {

        String sql = "INSERT INTO tasks (task_id, payload, status, result, created_at, updated_at) "
                + "VALUES (?, ?, 'PENDING', NULL, ?, ?)";

        String now = Instant.now().toString();

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, task.getTaskId());
            statement.setString(2, task.getPayload());
            statement.setString(3, now);
            statement.setString(4, now);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to save task " + task.getTaskId(), exception);
        }
    }

    @Override
    public void markSuccess(String taskId, String value) {
        updateStatus(taskId, "SUCCESS", value);
    }

    @Override
    public void markFailure(String taskId, String errorMessage) {
        updateStatus(taskId, "FAILED", errorMessage);
    }

    private void updateStatus(String taskId, String status, String result) {

        String sql = "UPDATE tasks SET status = ?, result = ?, updated_at = ? WHERE task_id = ?";

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setString(2, result);
            statement.setString(3, Instant.now().toString());
            statement.setString(4, taskId);
            statement.executeUpdate();

        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to update task " + taskId, exception);
        }
    }

    @Override
    public Optional<TaskRecord> findById(String taskId) {

        String sql = "SELECT task_id, payload, status, result, created_at, updated_at "
                + "FROM tasks WHERE task_id = ?";

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (!resultSet.next()) {
                    return Optional.empty();
                }

                return Optional.of(new TaskRecord(
                        resultSet.getString("task_id"),
                        resultSet.getString("payload"),
                        resultSet.getString("status"),
                        resultSet.getString("result"),
                        resultSet.getString("created_at"),
                        resultSet.getString("updated_at")
                ));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to find task " + taskId, exception);
        }
    }

    @Override
    public List<TaskRecord> findAll() {

        String sql = "SELECT task_id, payload, status, result, created_at, updated_at "
                + "FROM tasks ORDER BY created_at";

        List<TaskRecord> records = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(jdbcUrl);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                records.add(new TaskRecord(
                        resultSet.getString("task_id"),
                        resultSet.getString("payload"),
                        resultSet.getString("status"),
                        resultSet.getString("result"),
                        resultSet.getString("created_at"),
                        resultSet.getString("updated_at")
                ));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Failed to list tasks", exception);
        }

        return records;
    }
}
