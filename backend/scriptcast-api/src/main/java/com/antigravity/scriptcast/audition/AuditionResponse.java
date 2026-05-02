package com.antigravity.scriptcast.audition;

import com.antigravity.scriptcast.domain.entity.Audition;
import com.antigravity.scriptcast.domain.enums.AuditionResult;
import com.antigravity.scriptcast.domain.enums.AuditionStatus;

import java.time.Instant;
import java.util.UUID;

public record AuditionResponse(
        UUID id,
        UUID applicationId,
        UUID actorId,
        String actorName,
        UUID roleId,
        String roleName,
        UUID slotId,
        AuditionStatus status,
        AuditionResult result,
        boolean actorConfirmed,
        Instant createdAt
) {
    public static AuditionResponse from(Audition a) {
        return new AuditionResponse(
                a.getId(),
                a.getApplication().getId(),
                a.getApplication().getActor().getId(),
                a.getApplication().getActor().getName(),
                a.getApplication().getRole().getId(),
                a.getApplication().getRole().getRoleName(),
                a.getSlot().getId(),
                a.getStatus(),
                a.getResult(),
                a.isActorConfirmed(),
                a.getCreatedAt()
        );
    }
}
