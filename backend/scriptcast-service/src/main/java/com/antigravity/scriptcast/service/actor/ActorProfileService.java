package com.antigravity.scriptcast.service.actor;

import com.antigravity.scriptcast.domain.entity.*;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.persistence.repository.ActorProfileRepository;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.actor.dto.ActorProfileUpdateRequest;
import com.antigravity.scriptcast.service.actor.dto.AvailabilityRequest;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActorProfileService {

    private final ActorProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    // ─── Get or create profile ────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('ACTOR') or hasRole('ADMIN')")
    public ActorProfile getOrCreateProfile(UUID userId) {
        return profileRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", userId));
            ActorProfile profile = new ActorProfile();
            profile.setUser(user);
            ActorProfile saved = profileRepository.save(profile);
            log.info("Auto-created actor profile for user {}", userId);
            return saved;
        });
    }

    @Transactional(readOnly = true)
    public ActorProfile getByUserId(UUID userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ActorProfile for user", userId));
    }

    @Transactional(readOnly = true)
    public ActorProfile getById(UUID profileId) {
        return profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("ActorProfile", profileId));
    }

    // ─── Update profile ────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public ActorProfile updateProfile(UUID userId, ActorProfileUpdateRequest request) {
        ActorProfile profile = getOrCreateProfile(userId);
        Object before = snapshotProfile(profile);

        if (request.bio() != null)          profile.setBio(request.bio());
        if (request.dateOfBirth() != null)   profile.setDateOfBirth(request.dateOfBirth());
        if (request.location() != null)      profile.setLocation(request.location());
        if (request.heightCm() != null)      profile.setHeightCm(request.heightCm());
        if (request.gender() != null)        profile.setGender(request.gender());
        if (request.headshotUrl() != null)   profile.setHeadshotUrl(request.headshotUrl());
        if (request.skills() != null)        profile.setSkills(request.skills());
        if (request.portfolioUrls() != null) profile.setPortfolioUrls(request.portfolioUrls());

        if (request.experience() != null) {
            List<ExperienceEntry> entries = request.experience().stream()
                    .map(e -> new ExperienceEntry(e.title(), e.production(), e.role(),
                            e.director(), e.startYear(), e.endYear(), e.description()))
                    .toList();
            profile.getExperienceEntries().clear();
            profile.getExperienceEntries().addAll(entries);
        }

        // Recompute completeness score on every update
        int score = computeCompletenessScore(profile);
        profile.setCompletenessScore(score);
        profile.setCompleteBadge(score >= 80);

        ActorProfile saved = profileRepository.save(profile);
        auditService.log(userId, "ActorProfile", profile.getId(), AuditAction.UPDATE, before, saved);
        log.info("Profile {} updated — completeness: {}%", saved.getId(), score);
        return saved;
    }

    // ─── S3 pre-signed URL (headshot upload) ─────────────────────────────────

    /**
     * Returns a pre-signed URL the client can PUT directly to S3.
     * After upload, client calls confirmHeadshotUpload() to register the asset URL.
     * NOTE: Requires AWS SDK in classpath (configured separately).
     */
    @PreAuthorize("hasRole('ACTOR')")
    public String generateHeadshotUploadUrl(UUID userId) {
        // In a real deployment, use AmazonS3.generatePresignedUrl().
        // Returning a stub so the module compiles — replace with real S3 client.
        String key = "headshots/" + userId + "/" + UUID.randomUUID() + ".jpg";
        log.info("Generating presigned URL for key: {}", key);
        // Stub: return placeholder. Replace with actual S3 presigned URL generation.
        return "https://your-bucket.s3.amazonaws.com/" + key + "?presigned=stub";
    }

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public ActorProfile confirmHeadshotUpload(UUID userId, String assetUrl) {
        ActorProfile profile = getOrCreateProfile(userId);
        profile.setHeadshotUrl(assetUrl);
        int score = computeCompletenessScore(profile);
        profile.setCompletenessScore(score);
        profile.setCompleteBadge(score >= 80);
        ActorProfile saved = profileRepository.save(profile);
        auditService.log(userId, "ActorProfile", profile.getId(), AuditAction.UPDATE,
                null, "headshot confirmed: " + assetUrl);
        return saved;
    }

    // ─── Availability calendar ────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public ActorProfile addAvailabilityBlock(UUID userId, AvailabilityRequest request) {
        ActorProfile profile = getOrCreateProfile(userId);

        if (request.endDate().isBefore(request.startDate())) {
            throw new ConflictException("endDate must be after startDate");
        }

        ActorAvailability block = new ActorAvailability();
        block.setActorProfile(profile);
        block.setStartDate(request.startDate());
        block.setEndDate(request.endDate());
        block.setType(request.type());
        profile.getAvailabilityBlocks().add(block);

        // Recompute completeness after availability update
        int score = computeCompletenessScore(profile);
        profile.setCompletenessScore(score);
        profile.setCompleteBadge(score >= 80);

        return profileRepository.save(profile);
    }

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public ActorProfile removeAvailabilityBlock(UUID userId, UUID blockId) {
        ActorProfile profile = getOrCreateProfile(userId);
        boolean removed = profile.getAvailabilityBlocks()
                .removeIf(b -> b.getId().equals(blockId));
        if (!removed) {
            throw new ResourceNotFoundException("AvailabilityBlock", blockId);
        }
        return profileRepository.save(profile);
    }

    // ─── Completeness score ────────────────────────────────────────────────────

    public int computeCompletenessScore(ActorProfile profile) {
        int score = 0;
        if (profile.getHeadshotUrl() != null)                   score += 20;
        if (StringUtils.hasText(profile.getBio()))              score += 15;
        if (profile.getSkills() != null
                && profile.getSkills().size() >= 2)             score += 15;
        if (!profile.getExperienceEntries().isEmpty())           score += 15;
        if (!profile.getPortfolioUrls().isEmpty())               score += 20;
        if (profile.hasAvailabilityFilledFor30Days())            score += 15;
        return score;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private Object snapshotProfile(ActorProfile p) {
        return String.format("{score:%d, headshot:%s, skills:%d, experience:%d}",
                p.getCompletenessScore(),
                p.getHeadshotUrl() != null ? "set" : "null",
                p.getSkills() != null ? p.getSkills().size() : 0,
                p.getExperienceEntries().size());
    }
}
