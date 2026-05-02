package com.antigravity.scriptcast.service.admin;

import com.antigravity.scriptcast.domain.entity.AuditLog;
import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.AccountStatus;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.persistence.repository.AuditLogRepository;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.notification.EmailService;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;
    private final EmailService emailService;

    // ─── Users ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<User> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public User changeUserStatus(UUID targetUserId, UUID adminId, AccountStatus newStatus, String reason) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", targetUserId));

        AccountStatus before = user.getStatus();
        user.setStatus(newStatus);
        User saved = userRepository.save(user);

        auditService.logAuth(adminId, AuditAction.AUTH_REGISTER,
                "Admin changed user " + targetUserId + " status from " + before + " to " + newStatus
                + (reason != null ? ". Reason: " + reason : ""));

        log.info("Admin {} changed user {} status: {} -> {}", adminId, targetUserId, before, newStatus);
        return saved;
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void softDeleteUser(UUID targetUserId, UUID adminId) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", targetUserId));
        user.softDelete();
        userRepository.save(user);
        auditService.logAuth(adminId, AuditAction.AUTH_REGISTER, "Admin soft-deleted user " + targetUserId);
    }

    // ─── Audit log ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AuditLog> getAuditLog(Pageable pageable) {
        return auditLogRepository.findAllByOrderByTimestampDesc(pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AuditLog> getAuditLogForUser(UUID userId, Pageable pageable) {
        return auditLogRepository.findByActorId(userId, pageable);
    }
}
