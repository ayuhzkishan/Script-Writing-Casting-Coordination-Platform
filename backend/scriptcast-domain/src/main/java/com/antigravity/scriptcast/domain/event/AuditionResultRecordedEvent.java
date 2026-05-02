package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record AuditionResultRecordedEvent(UUID eventId, Instant occurredAt, UUID auditionId, UUID actorId, String result) implements DomainEvent {
    public static AuditionResultRecordedEvent of(UUID auditionId, UUID actorId, String result) {
        return new AuditionResultRecordedEvent(UUID.randomUUID(), Instant.now(), auditionId, actorId, result);
    }
}
