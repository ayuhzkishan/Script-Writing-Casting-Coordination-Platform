package com.antigravity.scriptcast.service.audition.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AuditionAssignRequest(
        @NotNull UUID applicationId,
        @NotNull UUID slotId
) {}
