package com.antigravity.scriptcast.service.actor.dto;

import com.antigravity.scriptcast.domain.enums.AvailabilityType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AvailabilityRequest(
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @NotNull AvailabilityType type
) {}
