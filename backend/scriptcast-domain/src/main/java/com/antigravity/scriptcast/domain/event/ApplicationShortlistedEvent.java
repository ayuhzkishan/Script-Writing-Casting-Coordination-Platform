package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ApplicationShortlistedEvent(UUID eventId, Instant occurredAt, UUID applicationId, UUID actorId, UUID roleId, String roleName) implements DomainEvent {
    public static ApplicationShortlistedEvent of(UUID applicationId, UUID actorId, UUID roleId, String roleName) {
        return new ApplicationShortlistedEvent(UUID.randomUUID(), Instant.now(), applicationId, actorId, roleId, roleName);
    }
}
