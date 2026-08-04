package org.example.service;

import java.util.UUID;
import org.example.model.Task;
import org.example.queue.TaskQueue;
import org.example.repository.TaskRepository;

public class TaskSubmissionService {

    private final TaskQueue queue;
    private final TaskRepository repository;

    public TaskSubmissionService(TaskQueue queue, TaskRepository repository) {
        this.queue = queue;
        this.repository = repository;
    }

    public String submit(String payload) {

        String taskId = UUID.randomUUID().toString();
        Task task = new Task(taskId, payload);

        repository.save(task);
        queue.submit(task);

        return taskId;
    }
}
