package org.example.event;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoggingEventListener implements EventListener {

    @Override
    public void onEvent(Event event) {
        log.info("Event received: type={}, source={}", event.type(), event.source());
    }
}
