package com.antigravity.scriptcast.application;

import com.antigravity.scriptcast.domain.entity.Application;
import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.application.ApplicationService;
import com.antigravity.scriptcast.service.application.dto.ApplicationCreateRequest;
import com.antigravity.scriptcast.service.application.dto.BulkShortlistRequest;
import com.antigravity.scriptcast.shared.ApiMeta;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/roles/{roleId}/applications")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> apply(
            @PathVariable UUID roleId,
            @RequestBody ApplicationCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Application app = applicationService.apply(principal.userId(), roleId, request);
        return ResponseEntity.status(201).body(ApiResponse.success(ApplicationResponse.from(app)));
    }

    @GetMapping("/applications/my")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<Object>> myApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        Page<Application> apps = applicationService.getActorApplications(
                principal.userId(), PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(
                apps.getContent().stream().map(ApplicationResponse::from).toList(),
                new ApiMeta(page, size, apps.getTotalElements(), null)));
    }

    @GetMapping("/roles/{roleId}/applications")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<Object>> getRoleApplications(
            @PathVariable UUID roleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Application> apps = applicationService.getRoleApplications(roleId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(
                apps.getContent().stream().map(ApplicationResponse::from).toList(),
                new ApiMeta(page, size, apps.getTotalElements(), null)));
    }

    @PostMapping("/applications/{applicationId}/withdraw")
    @PreAuthorize("hasRole('ACTOR')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> withdraw(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Application app = applicationService.withdraw(applicationId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(ApplicationResponse.from(app)));
    }

    @PostMapping("/applications/bulk-shortlist")
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR')")
    public ResponseEntity<ApiResponse<Void>> bulkShortlist(
            @RequestBody @Valid BulkShortlistRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        applicationService.bulkShortlist(request, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/applications/{applicationId}/reject")
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> reject(
            @PathVariable UUID applicationId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Application app = applicationService.reject(applicationId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(ApplicationResponse.from(app)));
    }

    @GetMapping("/roles/{roleId}/applications/compare")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> compareApplications(
            @PathVariable UUID roleId,
            @RequestParam List<UUID> appIds) {
        List<Application> apps = applicationService.compareApplications(roleId, appIds);
        return ResponseEntity.ok(ApiResponse.success(
                apps.stream().map(ApplicationResponse::from).toList()));
    }
}
