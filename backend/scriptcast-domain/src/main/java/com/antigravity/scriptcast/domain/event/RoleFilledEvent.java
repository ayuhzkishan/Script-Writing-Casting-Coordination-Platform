package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record RoleFilledEvent(UUID eventId, Instant occurredAt, UUID roleId, UUID selectedActorId) implements DomainEvent {
    public static RoleFilledEvent of(UUID roleId, UUID selectedActorId) {
        return new RoleFilledEvent(UUID.randomUUID(), Instant.now(), roleId, selectedActorId);
    }
}
