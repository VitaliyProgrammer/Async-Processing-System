package org.example.event;

public record Event(
        String type,
        Object source
) {
}
