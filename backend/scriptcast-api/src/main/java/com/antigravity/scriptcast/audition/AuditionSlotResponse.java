package com.antigravity.scriptcast.audition;

import com.antigravity.scriptcast.domain.entity.AuditionSlot;
import com.antigravity.scriptcast.domain.enums.SlotStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AuditionSlotResponse(
        UUID id,
        UUID coordinatorId,
        LocalDate date,
        LocalTime time,
        Integer durationMinutes,
        String location,
        String virtualLink,
        Integer maxActors,
        Integer currentBookings,
        SlotStatus status
) {
    public static AuditionSlotResponse from(AuditionSlot s) {
        return new AuditionSlotResponse(
                s.getId(),
                s.getCoordinator().getId(),
                s.getDate(),
                s.getTime(),
                s.getDurationMinutes(),
                s.getLocation(),
                s.getVirtualLink(),
                s.getMaxActors(),
                s.getCurrentBookings(),
                s.getStatus()
        );
    }
}
