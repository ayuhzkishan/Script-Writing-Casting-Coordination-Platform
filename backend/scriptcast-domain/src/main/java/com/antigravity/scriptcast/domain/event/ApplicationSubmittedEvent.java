package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record ApplicationSubmittedEvent(
        UUID eventId,
        Instant occurredAt,
        UUID applicationId,
        UUID actorId,
        UUID roleId,
        String roleName,
        String actorName
) implements DomainEvent {
    public static ApplicationSubmittedEvent of(UUID applicationId, UUID actorId, UUID roleId,
                                               String roleName, String actorName) {
        return new ApplicationSubmittedEvent(UUID.randomUUID(), Instant.now(),
                applicationId, actorId, roleId, roleName, actorName);
    }
}
