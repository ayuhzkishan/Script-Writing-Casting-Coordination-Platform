package com.antigravity.scriptcast.service.application;

import com.antigravity.scriptcast.domain.entity.Application;
import com.antigravity.scriptcast.domain.entity.Role;
import com.antigravity.scriptcast.domain.enums.ApplicationStatus;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.domain.event.ApplicationRejectedEvent;
import com.antigravity.scriptcast.persistence.repository.ApplicationRepository;
import com.antigravity.scriptcast.persistence.repository.RoleRepository;
import com.antigravity.scriptcast.service.notification.NotificationService;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Handles the re-casting flow: when a SELECTED actor withdraws or is manually de-selected
 * after casting, this service reopens the role and notifies the team.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReCastingFlowService {

    private final ApplicationRepository applicationRepository;
    private final RoleRepository roleRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Called when a SELECTED application is withdrawn post-selection.
     * Actions:
     *  1. Transition the application to WITHDRAWN.
     *  2. Set reopenFlag = true on the application.
     *  3. Re-open the role (FILLED → OPEN_FOR_APPLICATIONS).
     *  4. Notify the Director and Coordinator.
     *  5. Emit ApplicationRejectedEvent so the actor is also notified.
     */
    @Transactional
    @PreAuthorize("hasRole('ACTOR') or hasRole('DIRECTOR') or hasRole('ADMIN')")
    public Application triggerReCasting(UUID applicationId, UUID requestingUserId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

        if (app.getStatus() != ApplicationStatus.SELECTED) {
            throw new IllegalStateException(
                    "Re-casting flow can only be triggered for SELECTED applications. Current: "
                    + app.getStatus());
        }

        // 1. Withdraw the application
        ApplicationStatus before = app.getStatus();
        app.setStatus(ApplicationStatus.WITHDRAWN);
        app.setReopenFlag(true);
        applicationRepository.save(app);

        // 2. Re-open the role
        Role role = app.getRole();
        role.setStatus(com.antigravity.scriptcast.domain.enums.RoleStatus.OPEN_FOR_APPLICATIONS);
        roleRepository.save(role);

        auditService.log(requestingUserId, "Application", applicationId, AuditAction.UPDATE,
                "status:" + before, "status:WITHDRAWN+REOPEN");
        auditService.log(requestingUserId, "Role", role.getId(), AuditAction.UPDATE,
                "status:FILLED", "status:OPEN_FOR_APPLICATIONS (re-cast)");

        // 3. Notify actor
        eventPublisher.publishEvent(ApplicationRejectedEvent.of(
                applicationId, app.getActor().getId(), role.getId(), role.getRoleName()));

        // 4. Find and notify script author / director
        UUID directorId = role.getScript().getAuthor().getId();
        notificationService.createAndSend(directorId,
                com.antigravity.scriptcast.domain.enums.NotificationEventType.ROLE_PUBLISHED,
                java.util.Map.of(
                        "message", "Re-casting required for role: " + role.getRoleName(),
                        "roleId", role.getId().toString(),
                        "applicationId", applicationId.toString()
                ));

        log.info("Re-casting flow triggered: application {} withdrawn, role {} re-opened",
                applicationId, role.getId());
        return app;
    }

    /**
     * Returns all applications where reopenFlag = true (director needs to review).
     */
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public List<Application> getPendingReCasts(UUID scriptAuthorId) {
        return applicationRepository.findReopenFlagByRoleScriptAuthor(scriptAuthorId);
    }
}
