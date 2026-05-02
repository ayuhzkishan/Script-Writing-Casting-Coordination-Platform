package com.antigravity.scriptcast.domain.event;

import java.time.Instant;
import java.util.UUID;

public sealed interface DomainEvent permits
        ApplicationSubmittedEvent,
        ApplicationShortlistedEvent,
        ApplicationRejectedEvent,
        AuditionScheduledEvent,
        AuditionResultRecordedEvent,
        RolePublishedEvent,
        RoleFilledEvent,
        RoleCancelledEvent,
        ScriptUpdatedEvent,
        FeedbackPublishedEvent,
        UserSuspendedEvent {

    UUID eventId();
    Instant occurredAt();
}
