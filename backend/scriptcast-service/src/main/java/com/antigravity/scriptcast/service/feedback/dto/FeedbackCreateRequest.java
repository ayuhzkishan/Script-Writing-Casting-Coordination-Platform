package com.antigravity.scriptcast.service.feedback.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FeedbackCreateRequest(
        @NotNull @Min(1) @Max(10) Integer performance,
        @NotNull @Min(1) @Max(10) Integer physicalFit,
        @NotNull @Min(1) @Max(10) Integer range,
        @NotNull @Min(1) @Max(10) Integer directionResponsiveness,
        @NotNull @Min(1) @Max(10) Integer overallImpression,
        String comments,
        String directorRationale,
        boolean saveAsDraft
) {}
