package org.example.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;
import org.example.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SqliteTaskRepositoryTest {

    @TempDir
    Path tempDir;

    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        String dbPath = tempDir.resolve("test.db").toString();
        repository = new SqliteTaskRepository("jdbc:sqlite:" + dbPath, dbPath);
    }

    @Test
    void savedTaskIsFoundAsPending() {
        repository.save(new Task("task-1", "hello"));

        Optional<TaskRecord> record = repository.findById("task-1");

        assertTrue(record.isPresent());
        assertEquals("task-1", record.get().taskId());
        assertEquals("hello", record.get().payload());
        assertEquals("PENDING", record.get().status());
        assertEquals(null, record.get().result());
    }

    @Test
    void markSuccessUpdatesStatusAndResult() {
        repository.save(new Task("task-1", "hello"));

        repository.markSuccess("task-1", "processed: HELLO");

        TaskRecord record = repository.findById("task-1").orElseThrow();
        assertEquals("SUCCESS", record.status());
        assertEquals("processed: HELLO", record.result());
    }

    @Test
    void markFailureUpdatesStatusAndResult() {
        repository.save(new Task("task-1", "hello"));

        repository.markFailure("task-1", "boom");

        TaskRecord record = repository.findById("task-1").orElseThrow();
        assertEquals("FAILED", record.status());
        assertEquals("boom", record.result());
    }

    @Test
    void findByIdReturnsEmptyForUnknownTask() {
        assertEquals(Optional.empty(), repository.findById("missing"));
    }
}
