package org.example.producer;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.example.service.TaskSubmissionService;
import org.junit.jupiter.api.Test;

class RequestProducerTest {

    private final TaskSubmissionService submissionService = mock(TaskSubmissionService.class);

    @Test
    void submitsExactlyTaskCountTasksWithSequentialPayloads() {
        when(submissionService.submit(anyString())).thenReturn("id");

        new RequestProducer(submissionService, 3).produce();

        verify(submissionService).submit("data - 1");
        verify(submissionService).submit("data - 2");
        verify(submissionService).submit("data - 3");
        verifyNoMoreInteractions(submissionService);
    }

    @Test
    void producesNothingWhenTaskCountIsZero() {
        new RequestProducer(submissionService, 0).produce();

        verifyNoInteractions(submissionService);
    }
}
