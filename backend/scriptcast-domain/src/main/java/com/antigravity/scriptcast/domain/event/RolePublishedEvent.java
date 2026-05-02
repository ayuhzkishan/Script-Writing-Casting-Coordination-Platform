package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record RolePublishedEvent(UUID eventId, Instant occurredAt, UUID roleId, UUID scriptId, String roleName) implements DomainEvent {
    public static RolePublishedEvent of(UUID roleId, UUID scriptId, String roleName) {
        return new RolePublishedEvent(UUID.randomUUID(), Instant.now(), roleId, scriptId, roleName);
    }
}
