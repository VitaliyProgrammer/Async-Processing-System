package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;

import org.example.model.Task;
import org.example.queue.TaskQueue;
import org.example.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class
TaskSubmissionServiceTest {

    @Mock
    private TaskRepository repository;

    @Captor
    private ArgumentCaptor<Task> taskCaptor;

    @Test
    void submitSavesTaskBeforeQueueingItAndReturnsItsId() {
        TaskQueue queue = new TaskQueue(10);
        TaskSubmissionService service = new TaskSubmissionService(queue, repository);

        String taskId = service.submit("hello");

        assertNotNull(taskId);

        // the repository must see the task (as PENDING) before/at the same time
        // it's queued, so a client polling GET /tasks/{id} right after POST never 404s
        verify(repository).save(taskCaptor.capture());
        assertEquals(taskId, taskCaptor.getValue().getTaskId());
        assertEquals("hello", taskCaptor.getValue().getPayload());

        Task queued = queue.take();
        assertEquals(taskId, queued.getTaskId());
        assertEquals("hello", queued.getPayload());
    }

    @Test
    void eachSubmissionGetsAUniqueId() {
        TaskQueue queue = new TaskQueue(10);
        TaskSubmissionService service = new TaskSubmissionService(queue, repository);

        String first = service.submit("a");
        String second = service.submit("b");

        assertNotNull(first);
        assertNotNull(second);
        org.junit.jupiter.api.Assertions.assertNotEquals(first, second);
    }
}
