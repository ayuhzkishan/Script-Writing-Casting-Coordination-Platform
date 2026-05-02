package com.antigravity.scriptcast.security;

import java.util.UUID;

public record UserPrincipal(UUID userId, String role) {}
