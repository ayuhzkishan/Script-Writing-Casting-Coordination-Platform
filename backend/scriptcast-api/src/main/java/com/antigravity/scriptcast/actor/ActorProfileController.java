package com.antigravity.scriptcast.actor;

import com.antigravity.scriptcast.domain.entity.ActorProfile;
import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.actor.ActorProfileService;
import com.antigravity.scriptcast.service.actor.dto.ActorProfileUpdateRequest;
import com.antigravity.scriptcast.service.actor.dto.AvailabilityRequest;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/actors")
@RequiredArgsConstructor
public class ActorProfileController {

    private final ActorProfileService profileService;

    // ── My profile ────────────────────────────────────────────────────────────

    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ActorProfileResponse>> getMyProfile(
            @AuthenticationPrincipal UserPrincipal principal) {
        ActorProfile p = profileService.getOrCreateProfile(principal.userId());
        return ResponseEntity.ok(ApiResponse.success(ActorProfileResponse.from(p)));
    }

    @PatchMapping("/me/profile")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ActorProfileResponse>> updateMyProfile(
            @RequestBody ActorProfileUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ActorProfile p = profileService.updateProfile(principal.userId(), request);
        return ResponseEntity.ok(ApiResponse.success(ActorProfileResponse.from(p)));
    }

    // ── Headshot S3 upload ────────────────────────────────────────────────────

    @PostMapping("/me/profile/upload-url")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<Map<String, String>>> getUploadUrl(
            @AuthenticationPrincipal UserPrincipal principal) {
        String url = profileService.generateHeadshotUploadUrl(principal.userId());
        return ResponseEntity.ok(ApiResponse.success(Map.of("uploadUrl", url)));
    }

    @PostMapping("/me/profile/confirm-upload")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ActorProfileResponse>> confirmUpload(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        String assetUrl = body.get("assetUrl");
        ActorProfile p = profileService.confirmHeadshotUpload(principal.userId(), assetUrl);
        return ResponseEntity.ok(ApiResponse.success(ActorProfileResponse.from(p)));
    }

    // ── Availability calendar ─────────────────────────────────────────────────

    @PostMapping("/me/profile/availability")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ActorProfileResponse>> addAvailability(
            @RequestBody @Valid AvailabilityRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ActorProfile p = profileService.addAvailabilityBlock(principal.userId(), request);
        return ResponseEntity.status(201).body(ApiResponse.success(ActorProfileResponse.from(p)));
    }

    @DeleteMapping("/me/profile/availability/{blockId}")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ActorProfileResponse>> removeAvailability(
            @PathVariable UUID blockId,
            @AuthenticationPrincipal UserPrincipal principal) {
        ActorProfile p = profileService.removeAvailabilityBlock(principal.userId(), blockId);
        return ResponseEntity.ok(ApiResponse.success(ActorProfileResponse.from(p)));
    }

    // ── Public profile lookup ─────────────────────────────────────────────────

    @GetMapping("/{userId}/profile")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ActorProfileResponse>> getActorProfile(
            @PathVariable UUID userId) {
        ActorProfile p = profileService.getByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(ActorProfileResponse.from(p)));
    }
}
