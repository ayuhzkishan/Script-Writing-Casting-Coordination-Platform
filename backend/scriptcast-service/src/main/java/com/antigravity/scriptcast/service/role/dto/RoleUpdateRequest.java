package com.antigravity.scriptcast.service.role.dto;

import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.RoleVisibility;

import java.util.Set;

public record RoleUpdateRequest(
        String roleName,
        String description,
        Integer ageMin,
        Integer ageMax,
        String genderSpecification,
        Set<String> requiredSkills,
        Integer sceneCount,
        String characterNotes,
        RoleVisibility visibility,
        RoleStatus status
) {}
