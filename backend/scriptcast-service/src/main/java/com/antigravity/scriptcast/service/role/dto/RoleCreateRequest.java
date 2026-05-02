package com.antigravity.scriptcast.service.role.dto;

import com.antigravity.scriptcast.domain.enums.RoleVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RoleCreateRequest(
        @NotBlank @Size(max = 255) String roleName,
        String description,
        Integer ageMin,
        Integer ageMax,
        String genderSpecification,
        Set<String> requiredSkills,
        Integer sceneCount,
        String characterNotes,
        @NotNull RoleVisibility visibility
) {}
