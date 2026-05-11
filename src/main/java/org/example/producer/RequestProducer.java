package org.example.producer;

import org.example.model.Task;
import org.example.queue.TaskQueue;

public class RequestProducer {

    public static final int TASK_COUNT = 5;
    private final TaskQueue taskQueue;

    public RequestProducer(TaskQueue taskQueue) {
        this.taskQueue = taskQueue;
    }

    public void produce() {

        for (int i = 1; i <= TASK_COUNT; i++) {
            Task task = new Task("task - " + i, "data - " + i);
            taskQueue.submit(task);
            System.out.println(Thread.currentThread().getName() + " produced: " + task);
        }
    }
}
