package com.antigravity.scriptcast.service.audition.dto;

import com.antigravity.scriptcast.domain.enums.AuditionResult;
import jakarta.validation.constraints.NotNull;

public record AuditionResultRequest(
        @NotNull AuditionResult result,
        String notes
) {}
