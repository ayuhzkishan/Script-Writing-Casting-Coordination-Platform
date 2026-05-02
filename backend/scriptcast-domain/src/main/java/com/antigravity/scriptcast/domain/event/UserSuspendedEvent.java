package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record UserSuspendedEvent(UUID eventId, Instant occurredAt, UUID userId, String email) implements DomainEvent {
    public static UserSuspendedEvent of(UUID userId, String email) {
        return new UserSuspendedEvent(UUID.randomUUID(), Instant.now(), userId, email);
    }
}
