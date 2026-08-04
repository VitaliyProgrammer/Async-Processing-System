package org.example.api.dto;

import org.example.repository.TaskRecord;

public record TaskResponse(String taskId, String status, String result, String createdAt, String updatedAt) {

    public static TaskResponse from(TaskRecord record) {
        return new TaskResponse(
                record.taskId(), record.status(), record.result(), record.createdAt(), record.updatedAt());
    }
}
