package com.antigravity.scriptcast.service.auth.dto;

import com.antigravity.scriptcast.domain.enums.UserRole;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UUID userId,
        UserRole role,
        String name
) {}
