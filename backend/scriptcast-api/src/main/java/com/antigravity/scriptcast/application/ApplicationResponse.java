package com.antigravity.scriptcast.application;

import com.antigravity.scriptcast.domain.entity.Application;
import com.antigravity.scriptcast.domain.enums.ApplicationStatus;

import java.time.Instant;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        UUID actorId,
        String actorName,
        UUID roleId,
        String roleName,
        ApplicationStatus status,
        String coverNote,
        Instant appliedAt,
        boolean reopenFlag
) {
    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(
                a.getId(),
                a.getActor().getId(),
                a.getActor().getName(),
                a.getRole().getId(),
                a.getRole().getRoleName(),
                a.getStatus(),
                a.getCoverNote(),
                a.getAppliedAt(),
                a.isReopenFlag()
        );
    }
}
