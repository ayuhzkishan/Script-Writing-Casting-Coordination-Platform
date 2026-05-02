package com.antigravity.scriptcast.actor;

import com.antigravity.scriptcast.domain.entity.ActorAvailability;
import com.antigravity.scriptcast.domain.entity.ActorProfile;
import com.antigravity.scriptcast.domain.entity.ExperienceEntry;
import com.antigravity.scriptcast.domain.enums.AvailabilityType;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record ActorProfileResponse(
        UUID id,
        UUID userId,
        String name,
        String email,
        String headshotUrl,
        String bio,
        LocalDate dateOfBirth,
        String location,
        Integer heightCm,
        String gender,
        Set<String> skills,
        List<String> portfolioUrls,
        List<ExperienceResponse> experience,
        List<AvailabilityResponse> availability,
        int completenessScore,
        boolean completeBadge
) {
    public static ActorProfileResponse from(ActorProfile p) {
        return new ActorProfileResponse(
                p.getId(),
                p.getUser().getId(),
                p.getUser().getName(),
                p.getUser().getEmail(),
                p.getHeadshotUrl(),
                p.getBio(),
                p.getDateOfBirth(),
                p.getLocation(),
                p.getHeightCm(),
                p.getGender(),
                p.getSkills(),
                p.getPortfolioUrls(),
                p.getExperienceEntries().stream().map(ExperienceResponse::from).toList(),
                p.getAvailabilityBlocks().stream().map(AvailabilityResponse::from).toList(),
                p.getCompletenessScore(),
                p.isCompleteBadge()
        );
    }

    public record ExperienceResponse(
            String title, String production, String role,
            String director, Integer startYear, Integer endYear, String description
    ) {
        public static ExperienceResponse from(ExperienceEntry e) {
            return new ExperienceResponse(e.getTitle(), e.getProduction(), e.getRole(),
                    e.getDirector(), e.getStartYear(), e.getEndYear(), e.getDescription());
        }
    }

    public record AvailabilityResponse(
            UUID id, LocalDate startDate, LocalDate endDate, AvailabilityType type
    ) {
        public static AvailabilityResponse from(ActorAvailability a) {
            return new AvailabilityResponse(a.getId(), a.getStartDate(), a.getEndDate(), a.getType());
        }
    }
}
