package com.antigravity.scriptcast.feedback;

import com.antigravity.scriptcast.domain.entity.Feedback;
import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.feedback.FeedbackService;
import com.antigravity.scriptcast.service.feedback.dto.FeedbackCreateRequest;
import com.antigravity.scriptcast.service.feedback.dto.FeedbackUpdateRequest;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auditions/{auditionId}/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    // ── Director: create feedback (draft or direct submit) ────────────────────

    @PostMapping
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> create(
            @PathVariable UUID auditionId,
            @RequestBody @Valid FeedbackCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Feedback fb = feedbackService.createFeedback(auditionId, principal.userId(), request);
        return ResponseEntity.status(201).body(ApiResponse.success(FeedbackResponse.from(fb)));
    }

    // ── Director: update while PENDING/DRAFT ──────────────────────────────────

    @PatchMapping("/{feedbackId}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> update(
            @PathVariable UUID auditionId,
            @PathVariable UUID feedbackId,
            @RequestBody FeedbackUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Feedback fb = feedbackService.updateFeedback(feedbackId, principal.userId(), request);
        return ResponseEntity.ok(ApiResponse.success(FeedbackResponse.from(fb)));
    }

    // ── Pipeline transitions ──────────────────────────────────────────────────

    @PostMapping("/{feedbackId}/submit")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> submit(
            @PathVariable UUID auditionId,
            @PathVariable UUID feedbackId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                FeedbackResponse.from(feedbackService.submit(feedbackId, principal.userId()))));
    }

    @PostMapping("/{feedbackId}/validate")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> validate(
            @PathVariable UUID auditionId,
            @PathVariable UUID feedbackId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                FeedbackResponse.from(feedbackService.validate(feedbackId, principal.userId()))));
    }

    @PostMapping("/{feedbackId}/publish")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> publish(
            @PathVariable UUID auditionId,
            @PathVariable UUID feedbackId,
            @RequestParam(defaultValue = "true") boolean visibleToActor,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                FeedbackResponse.from(feedbackService.publish(feedbackId, principal.userId(), visibleToActor))));
    }

    @PostMapping("/{feedbackId}/dispute")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'ACTOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> dispute(
            @PathVariable UUID auditionId,
            @PathVariable UUID feedbackId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
                FeedbackResponse.from(feedbackService.dispute(feedbackId, principal.userId()))));
    }

    // ── Read endpoints ────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getForAudition(
            @PathVariable UUID auditionId) {
        return ResponseEntity.ok(ApiResponse.success(
                FeedbackResponse.from(feedbackService.getForAudition(auditionId))));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<FeedbackResponse>> getMyFeedback(
            @PathVariable UUID auditionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Feedback fb = feedbackService.getMyFeedback(auditionId, principal.userId());
        // Strip director rationale from actor view
        FeedbackResponse full = FeedbackResponse.from(fb);
        FeedbackResponse actorView = new FeedbackResponse(
                full.id(), full.auditionId(), full.actorId(),
                full.ratings(), full.comments(),
                null, // directorRationale hidden from actors
                full.status(), full.visibleToActor(),
                full.createdAt(), full.updatedAt()
        );
        return ResponseEntity.ok(ApiResponse.success(actorView));
    }
}
