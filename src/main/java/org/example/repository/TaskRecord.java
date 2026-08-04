package org.example.repository;

public record TaskRecord(
        String taskId,
        String payload,
        String status,
        String result,
        String createdAt,
        String updatedAt
) {
}
