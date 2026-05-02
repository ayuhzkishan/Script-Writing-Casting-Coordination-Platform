package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record RoleCancelledEvent(UUID eventId, Instant occurredAt, UUID roleId, String roleName) implements DomainEvent {
    public static RoleCancelledEvent of(UUID roleId, String roleName) {
        return new RoleCancelledEvent(UUID.randomUUID(), Instant.now(), roleId, roleName);
    }
}
