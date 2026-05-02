package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record AuditionScheduledEvent(UUID eventId, Instant occurredAt, UUID auditionId, UUID actorId, UUID slotId) implements DomainEvent {
    public static AuditionScheduledEvent of(UUID auditionId, UUID actorId, UUID slotId) {
        return new AuditionScheduledEvent(UUID.randomUUID(), Instant.now(), auditionId, actorId, slotId);
    }
}
