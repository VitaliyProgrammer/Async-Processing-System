package org.example.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import lombok.extern.slf4j.Slf4j;
import org.example.util.RetryUtil;

@Slf4j
public class EventManager {

    private final ExecutorService executor;

    private final List<EventListener> listeners = new CopyOnWriteArrayList<>();

    private static final int MAX_RETRIES = 3;

    public EventManager(ExecutorService executor) {
        this.executor = executor;
    }

    public void registration(EventListener listener) {
        listeners.add(listener);
    }

    public void unRegistration(EventListener listener) {
        listeners.remove(listener);
    }

    public void publish(Event event) {

        for (EventListener listener : listeners) {

            executor.submit(() -> dispatch(listener, event));

        }
    }

    private void dispatch(EventListener listener, Event event) {

        try {
            RetryUtil.executeWithRetry(() -> listener.onEvent(event), MAX_RETRIES);
        } catch (Exception exception) {

            log.error("Listener permanently failed after retries: {}, event: {}",
                    listener, event, exception);
        }
    }
}
