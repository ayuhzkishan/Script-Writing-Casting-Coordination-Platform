package com.antigravity.scriptcast.service.actor.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record ActorProfileUpdateRequest(
        String headshotUrl,
        String bio,
        LocalDate dateOfBirth,
        String location,
        Integer heightCm,
        String gender,
        Set<String> skills,           // taxonomy IDs
        List<String> portfolioUrls,
        List<ExperienceEntryRequest> experience
) {
    public record ExperienceEntryRequest(
            String title,
            String production,
            String role,
            String director,
            Integer startYear,
            Integer endYear,
            String description
    ) {}
}
