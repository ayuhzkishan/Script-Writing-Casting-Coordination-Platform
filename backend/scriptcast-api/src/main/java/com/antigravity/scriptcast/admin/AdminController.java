package com.antigravity.scriptcast.admin;

import com.antigravity.scriptcast.domain.entity.AuditLog;
import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.AccountStatus;
import com.antigravity.scriptcast.security.UserPrincipal;
import com.antigravity.scriptcast.service.admin.AdminService;
import com.antigravity.scriptcast.shared.ApiResponse;
import com.antigravity.scriptcast.shared.ApiMeta;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ── Users ─────────────────────────────────────────────────────────────────

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<java.util.List<AdminUserResponse>>> listUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<User> page = adminService.listUsers(pageable);
        return ResponseEntity.ok(ApiResponse.success(
                page.getContent().stream().map(AdminUserResponse::from).toList(),
                new ApiMeta(page.getNumber(), page.getSize(), page.getTotalElements(), null)));
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<AdminUserResponse>> getUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ApiResponse.success(AdminUserResponse.from(adminService.getUser(userId))));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponse<AdminUserResponse>> changeStatus(
            @PathVariable UUID userId,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        AccountStatus newStatus = AccountStatus.valueOf(body.get("status").toUpperCase());
        String reason = body.get("reason");
        User updated = adminService.changeUserStatus(userId, principal.userId(), newStatus, reason);
        return ResponseEntity.ok(ApiResponse.success(AdminUserResponse.from(updated)));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable UUID userId,
            @AuthenticationPrincipal UserPrincipal principal) {
        adminService.softDeleteUser(userId, principal.userId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    // ── Audit log ─────────────────────────────────────────────────────────────

    @GetMapping("/audit-log")
    public ResponseEntity<ApiResponse<java.util.List<AuditLog>>> getAuditLog(
            @PageableDefault(size = 50, sort = "timestamp") Pageable pageable) {
        Page<AuditLog> page = adminService.getAuditLog(pageable);
        return ResponseEntity.ok(ApiResponse.success(
                page.getContent(),
                new ApiMeta(page.getNumber(), page.getSize(), page.getTotalElements(), null)));
    }

    @GetMapping("/audit-log/users/{userId}")
    public ResponseEntity<ApiResponse<java.util.List<AuditLog>>> getUserAuditLog(
            @PathVariable UUID userId,
            @PageableDefault(size = 50) Pageable pageable) {
        Page<AuditLog> page = adminService.getAuditLogForUser(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(
                page.getContent(),
                new ApiMeta(page.getNumber(), page.getSize(), page.getTotalElements(), null)));
    }
}
