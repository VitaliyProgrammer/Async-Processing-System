package org.example.queue;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import org.example.model.Task;

public class TaskQueue {

    private final BlockingQueue<Task> queue;

    public TaskQueue(int capacity) {
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    public void submit(Task task) {
        try {
            queue.put(task);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while submitting task!");
        }
    }

    public Task take() {
        try {
            return queue.take();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while taking task!");
        }
    }

    public int size() {
        return queue.size();
    }
}
