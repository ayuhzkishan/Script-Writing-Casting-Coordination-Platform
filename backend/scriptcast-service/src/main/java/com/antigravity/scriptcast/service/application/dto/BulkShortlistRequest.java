package com.antigravity.scriptcast.service.application.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

public record BulkShortlistRequest(@NotEmpty List<UUID> applicationIds) {}
