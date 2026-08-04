package org.example.model;

public sealed interface Result permits Result.Success, Result.Failure {

    String taskId();

    record Success(String taskId, String value) implements Result {
    }

    record Failure(String taskId, String errorMessage) implements Result {
    }
}
