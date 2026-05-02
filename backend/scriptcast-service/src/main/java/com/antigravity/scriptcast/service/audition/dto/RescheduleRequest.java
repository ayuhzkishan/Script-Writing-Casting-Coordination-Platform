package com.antigravity.scriptcast.service.audition.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record RescheduleRequest(
        UUID newSlotId
) {}
