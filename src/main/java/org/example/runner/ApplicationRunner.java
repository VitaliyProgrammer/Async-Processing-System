package org.example.runner;

import java.util.concurrent.ExecutorService;
import org.example.cache.Cache;
import org.example.cache.CacheService;
import org.example.event.Event;
import org.example.event.EventManager;
import org.example.executor.ExecutorManager;
import org.example.producer.RequestProducer;
import org.example.queue.TaskQueue;
import org.example.service.ProcessingService;
import org.example.worker.Worker;
import org.example.worker.handle.WorkerHandler;

public class ApplicationRunner {

    public void run() {

        ExecutorManager executorManager = new ExecutorManager();

        try {

            ExecutorService workerExecutor = executorManager.getWorkerExecutor();
            ExecutorService processingExecutor = executorManager.getProcessingExecutor();

            TaskQueue queue = new TaskQueue();
            Cache cache = new CacheService();

            EventManager eventManager = new EventManager(processingExecutor);

            ProcessingService service = new ProcessingService(processingExecutor, cache);

            int maxTasks = RequestProducer.TASK_COUNT / 2;

            Worker worker1 = new Worker(queue, service, maxTasks);
            Worker worker2 = new Worker(queue, service, maxTasks);

            WorkerHandler handler1 = new WorkerHandler(workerExecutor.submit(worker1));
            WorkerHandler handler2 = new WorkerHandler(workerExecutor.submit(worker2));

            RequestProducer producer = new RequestProducer(queue);

            eventManager.publish(new Event("SYSTEM_START", "Runner"));

            producer.produce();

            eventManager.publish(new Event("SYSTEM_SUBMITTED", "Runner"));

            handler1.await();
            handler2.await();

            workerExecutor.shutdown();
            processingExecutor.shutdown();

            eventManager.publish(new Event("SYSTEM_SHUTDOWN", "Runner"));

            System.out.println("System finished execution!");

        } finally {
            executorManager.shutdown();
        }
    }
}
