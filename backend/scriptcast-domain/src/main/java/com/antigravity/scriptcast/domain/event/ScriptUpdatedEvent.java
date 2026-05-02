package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ScriptUpdatedEvent(UUID eventId, Instant occurredAt, UUID scriptId, UUID authorId, int newVersionNumber) implements DomainEvent {
    public static ScriptUpdatedEvent of(UUID scriptId, UUID authorId, int newVersionNumber) {
        return new ScriptUpdatedEvent(UUID.randomUUID(), Instant.now(), scriptId, authorId, newVersionNumber);
    }
}
