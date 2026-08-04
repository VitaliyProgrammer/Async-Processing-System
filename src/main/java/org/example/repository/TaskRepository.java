package org.example.repository;

import java.util.List;
import java.util.Optional;
import org.example.model.Task;

public interface TaskRepository {

    void save(Task task);

    void markSuccess(String taskId, String value);

    void markFailure(String taskId, String errorMessage);

    Optional<TaskRecord> findById(String taskId);

    List<TaskRecord> findAll();
}
