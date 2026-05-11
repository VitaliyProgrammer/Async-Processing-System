package org.example.worker;

import org.example.model.Result;
import org.example.model.Task;
import org.example.queue.TaskQueue;
import org.example.service.ProcessingService;

public class Worker implements Runnable {

    private final TaskQueue taskQueue;
    private final ProcessingService service;

    private final int maxTasks;

    public Worker(TaskQueue taskQueue, ProcessingService service, int maxTasks) {
        this.taskQueue = taskQueue;
        this.service = service;
        this.maxTasks = maxTasks;
    }

    @Override
    public void run() {

        int processedTasks = 0;

        while (processedTasks < maxTasks && !Thread.currentThread().isInterrupted()) {

            Task task = taskQueue.take();

            try {
                Result result = service.process(task).join();
                System.out.println(Thread.currentThread().getName() + " result: " + result);

            } catch (Exception exception) {
                System.out.println(Thread.currentThread().getName()
                        + " failed task " + task.getTaskId() + ": " + exception.getMessage());
            }

            processedTasks++;
        }
    }
}
