package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public record FeedbackPublishedEvent(UUID eventId, Instant occurredAt, UUID feedbackId, UUID auditionId, UUID actorId) implements DomainEvent {
    public static FeedbackPublishedEvent of(UUID feedbackId, UUID auditionId, UUID actorId) {
        return new FeedbackPublishedEvent(UUID.randomUUID(), Instant.now(), feedbackId, auditionId, actorId);
    }
}
