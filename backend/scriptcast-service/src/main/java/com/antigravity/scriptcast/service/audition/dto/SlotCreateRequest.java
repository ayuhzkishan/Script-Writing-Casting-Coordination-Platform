package com.antigravity.scriptcast.service.audition.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record SlotCreateRequest(
        @NotNull @Future LocalDate date,
        @NotNull LocalTime time,
        @NotNull @Min(15) Integer durationMinutes,
        String location,
        String virtualLink,
        @NotNull @Min(1) Integer maxActors
) {}
