package com.antigravity.scriptcast.role;

import com.antigravity.scriptcast.domain.entity.Role;
import com.antigravity.scriptcast.domain.entity.RoleRequirements;
import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.RoleVisibility;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record RoleResponse(
        UUID id,
        UUID scriptId,
        String scriptTitle,
        UUID authorId,
        String roleName,
        String description,
        RequirementsResponse requirements,
        RoleVisibility visibility,
        RoleStatus status,
        String publicCastingUrl,
        Instant createdAt,
        Instant updatedAt
) {
    public static RoleResponse from(Role r) {
        RequirementsResponse req = null;
        if (r.getRequirements() != null) {
            RoleRequirements rr = r.getRequirements();
            req = new RequirementsResponse(
                    rr.ageMin(), rr.ageMax(), rr.genderSpecification(),
                    rr.requiredSkills(), rr.sceneCount(), rr.characterNotes()
            );
        }
        return new RoleResponse(
                r.getId(),
                r.getScript().getId(),
                r.getScript().getTitle(),
                r.getScript().getAuthor().getId(),
                r.getRoleName(),
                r.getDescription(),
                req,
                r.getVisibility(),
                r.getStatus(),
                r.getPublicCastingUrl(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }

    public record RequirementsResponse(
            Integer ageMin,
            Integer ageMax,
            String genderSpecification,
            Set<String> requiredSkills,
            Integer sceneCount,
            String characterNotes
    ) {}
}
