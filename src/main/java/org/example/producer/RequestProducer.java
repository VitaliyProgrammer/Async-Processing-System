package org.example.producer;

import lombok.extern.slf4j.Slf4j;
import org.example.service.TaskSubmissionService;

@Slf4j
public class RequestProducer {

    private final TaskSubmissionService submissionService;
    private final int taskCount;

    public RequestProducer(TaskSubmissionService submissionService, int taskCount) {
        this.submissionService = submissionService;
        this.taskCount = taskCount;
    }

    public void produce() {

        for (int i = 1; i <= taskCount; i++) {
            String taskId = submissionService.submit("data - " + i);
            log.info("{} produced demo task {}", Thread.currentThread().getName(), taskId);
        }
    }
}
