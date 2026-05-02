package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ApplicationRejectedEvent(UUID eventId, Instant occurredAt, UUID applicationId, UUID actorId, UUID roleId, String roleName) implements DomainEvent {
    public static ApplicationRejectedEvent of(UUID applicationId, UUID actorId, UUID roleId, String roleName) {
        return new ApplicationRejectedEvent(UUID.randomUUID(), Instant.now(), applicationId, actorId, roleId, roleName);
    }
}
