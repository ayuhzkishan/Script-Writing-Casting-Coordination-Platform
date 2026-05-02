package com.antigravity.scriptcast.audition;

import com.antigravity.scriptcast.domain.entity.Audition;
import com.antigravity.scriptcast.domain.entity.AuditionSlot;
import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.audition.AuditionService;
import com.antigravity.scriptcast.service.audition.dto.*;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AuditionController {

    private final AuditionService auditionService;

    // ── Slot endpoints ────────────────────────────────────────────────────────

    @PostMapping("/audition-slots")
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<AuditionSlotResponse>> createSlot(
            @RequestBody @Valid SlotCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        AuditionSlot slot = auditionService.createSlot(principal.userId(), request);
        return ResponseEntity.status(201).body(ApiResponse.success(AuditionSlotResponse.from(slot)));
    }

    @GetMapping("/audition-slots/open")
    public ResponseEntity<ApiResponse<List<AuditionSlotResponse>>> listOpenSlots() {
        List<AuditionSlotResponse> slots = auditionService.listOpenSlots()
                .stream().map(AuditionSlotResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success(slots));
    }

    // ── Audition scheduling ───────────────────────────────────────────────────

    @PostMapping("/auditions")
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<AuditionResponse>> assignActor(
            @RequestBody @Valid AuditionAssignRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Audition audition = auditionService.assignActorToSlot(principal.userId(), request);
        return ResponseEntity.status(201).body(ApiResponse.success(AuditionResponse.from(audition)));
    }

    @PatchMapping("/auditions/{auditionId}/confirm")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<AuditionResponse>> confirmAttendance(
            @PathVariable UUID auditionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Audition audition = auditionService.confirmAttendance(auditionId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(AuditionResponse.from(audition)));
    }

    @PatchMapping("/auditions/{auditionId}/reschedule")
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<AuditionResponse>> reschedule(
            @PathVariable UUID auditionId,
            @RequestBody @Valid RescheduleRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Audition audition = auditionService.reschedule(auditionId, principal.userId(), request);
        return ResponseEntity.ok(ApiResponse.success(AuditionResponse.from(audition)));
    }

    @PatchMapping("/auditions/{auditionId}/cancel")
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'ACTOR')")
    public ResponseEntity<ApiResponse<AuditionResponse>> cancel(
            @PathVariable UUID auditionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Audition audition = auditionService.cancel(auditionId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(AuditionResponse.from(audition)));
    }

    @PatchMapping("/auditions/{auditionId}/result")
    @PreAuthorize("hasRole('DIRECTOR')")
    public ResponseEntity<ApiResponse<AuditionResponse>> recordResult(
            @PathVariable UUID auditionId,
            @RequestBody @Valid AuditionResultRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Audition audition = auditionService.recordResult(auditionId, principal.userId(), request);
        return ResponseEntity.ok(ApiResponse.success(AuditionResponse.from(audition)));
    }

    @PatchMapping("/auditions/{auditionId}/no-show")
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<AuditionResponse>> markNoShow(
            @PathVariable UUID auditionId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Audition audition = auditionService.markNoShow(auditionId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(AuditionResponse.from(audition)));
    }

    // ── Actor's own auditions ─────────────────────────────────────────────────

    @GetMapping("/auditions/my")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<List<AuditionResponse>>> myAuditions(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<AuditionResponse> auditions = auditionService.getMyUpcomingAuditions(principal.userId())
                .stream().map(AuditionResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success(auditions));
    }

    // ── Slot's auditions (coordinator/director view) ──────────────────────────

    @GetMapping("/audition-slots/{slotId}/auditions")
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR')")
    public ResponseEntity<ApiResponse<List<AuditionResponse>>> slotAuditions(
            @PathVariable UUID slotId) {
        List<AuditionResponse> auditions = auditionService.getSlotAuditions(slotId)
                .stream().map(AuditionResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success(auditions));
    }
}
