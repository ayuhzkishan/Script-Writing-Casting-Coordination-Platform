package com.antigravity.scriptcast.admin;

import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.AccountStatus;
import com.antigravity.scriptcast.domain.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

public record AdminUserResponse(
        UUID id,
        String email,
        String name,
        UserRole role,
        AccountStatus status,
        Instant createdAt
) {
    public static AdminUserResponse from(User u) {
        return new AdminUserResponse(u.getId(), u.getEmail(), u.getName(),
                u.getRole(), u.getStatus(), u.getCreatedAt());
    }
}
