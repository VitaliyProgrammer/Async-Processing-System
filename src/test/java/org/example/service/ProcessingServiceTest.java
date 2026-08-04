package org.example.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.example.cache.Cache;
import org.example.model.Result;
import org.example.model.Task;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProcessingServiceTest {

    @Mock
    private Cache cache;

    private ExecutorService executor;

    @BeforeEach
    void setUp() {
        executor = Executors.newFixedThreadPool(2);
    }

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    @Test
    void processReturnsCachedResultWithoutRunningThePipeline() {
        Result.Success cached = new Result.Success("task-1", "cached-value");
        when(cache.get("task-1")).thenReturn(cached);

        ProcessingService service = new ProcessingService(executor, cache, 10);
        Result result = service.process(new Task("task-1", "payload")).join();

        assertSame(cached, result);
        verify(cache, never()).put(anyString(), any());
    }

    @Test
    void processEnrichesTransformsAndCachesOnSuccess() {
        when(cache.get("task-1")).thenReturn(null);

        ProcessingService service = new ProcessingService(executor, cache, 10);
        Result result = service.process(new Task("task-1", "hello")).join();

        Result.Success success = assertInstanceOf(Result.Success.class, result);
        assertEquals("task-1", success.taskId());
        // enrich: "hello" -> "hello - enriched"; transform uppercases it
        assertEquals("processed: HELLO - ENRICHED", success.value());

        verify(cache).put("task-1", success);
    }

    // If a processing stage gets interrupted mid-run, process() should still
    // return a Result.Failure instead of throwing.
    @Test
    void processReturnsFailureResultWhenAStageIsInterrupted() throws Exception {
        when(cache.get("task-1")).thenReturn(null);

        ExecutorService singleThreadExecutor = Executors.newSingleThreadExecutor();
        try {
            ProcessingService service = new ProcessingService(singleThreadExecutor, cache, 300);

            CompletableFuture<Result> future = service.process(new Task("task-1", "hello"));

            Thread.sleep(50); // let the stage enter its sleep(300) call
            singleThreadExecutor.shutdownNow(); // interrupts the running stage

            Result result = future.get(2, TimeUnit.SECONDS);

            Result.Failure failure = assertInstanceOf(Result.Failure.class, result);
            assertEquals("task-1", failure.taskId());
            assertTrue(failure.errorMessage().toLowerCase().contains("interrupt"));
        } finally {
            singleThreadExecutor.shutdownNow();
        }
    }
}
