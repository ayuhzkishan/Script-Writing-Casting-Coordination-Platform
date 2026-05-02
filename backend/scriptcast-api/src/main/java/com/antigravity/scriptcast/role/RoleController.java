package com.antigravity.scriptcast.role;

import com.antigravity.scriptcast.domain.entity.Role;
import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.RoleVisibility;
import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.role.RoleService;
import com.antigravity.scriptcast.service.role.dto.RoleCreateRequest;
import com.antigravity.scriptcast.service.role.dto.RoleUpdateRequest;
import com.antigravity.scriptcast.shared.ApiMeta;
import com.antigravity.scriptcast.shared.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    // ── Public / open endpoints ───────────────────────────────────────────────

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<Object>> listPublicRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Role> roles = roleService.listPublicOpenRoles(
                PageRequest.of(page, size, Sort.by("updatedAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(
                roles.getContent().stream().map(RoleResponse::from).toList(),
                new ApiMeta(page, size, roles.getTotalElements(), null)));
    }

    @GetMapping("/roles/{roleId}")
    public ResponseEntity<ApiResponse<RoleResponse>> getRole(@PathVariable UUID roleId) {
        return ResponseEntity.ok(ApiResponse.success(RoleResponse.from(roleService.getRole(roleId))));
    }

    @GetMapping("/scripts/{scriptId}/roles")
    public ResponseEntity<ApiResponse<Object>> listScriptRoles(
            @PathVariable UUID scriptId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Role> roles = roleService.listRolesByScript(scriptId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success(
                roles.getContent().stream().map(RoleResponse::from).toList(),
                new ApiMeta(page, size, roles.getTotalElements(), null)));
    }

    // ── Director-only write endpoints ────────────────────────────────────────

    @PostMapping("/scripts/{scriptId}/roles")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public ResponseEntity<ApiResponse<RoleResponse>> createRole(
            @PathVariable UUID scriptId,
            @RequestBody @Valid RoleCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Role role = roleService.createRole(scriptId, principal.userId(), request);
        return ResponseEntity.status(201).body(ApiResponse.success(RoleResponse.from(role)));
    }

    @PatchMapping("/roles/{roleId}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
            @PathVariable UUID roleId,
            @RequestBody RoleUpdateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Role role = roleService.updateRole(roleId, principal.userId(), request);
        return ResponseEntity.ok(ApiResponse.success(RoleResponse.from(role)));
    }

    @PostMapping("/roles/{roleId}/status")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public ResponseEntity<ApiResponse<RoleResponse>> transitionStatus(
            @PathVariable UUID roleId,
            @RequestBody RoleStatusRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        Role role = roleService.transitionStatus(roleId, principal.userId(), request.status());
        return ResponseEntity.ok(ApiResponse.success(RoleResponse.from(role)));
    }

    @PostMapping("/roles/{roleId}/clone")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public ResponseEntity<ApiResponse<RoleResponse>> cloneRole(
            @PathVariable UUID roleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        Role role = roleService.cloneRole(roleId, principal.userId());
        return ResponseEntity.status(201).body(ApiResponse.success(RoleResponse.from(role)));
    }

    @DeleteMapping("/roles/{roleId}")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public ResponseEntity<ApiResponse<Void>> deleteRole(
            @PathVariable UUID roleId,
            @AuthenticationPrincipal UserPrincipal principal) {
        roleService.deleteRole(roleId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ── Inline helper record ──────────────────────────────────────────────────
    record RoleStatusRequest(RoleStatus status) {}
}
