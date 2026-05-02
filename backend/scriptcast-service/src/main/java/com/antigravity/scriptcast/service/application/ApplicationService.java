package com.antigravity.scriptcast.service.application;

import com.antigravity.scriptcast.domain.entity.Application;
import com.antigravity.scriptcast.domain.entity.Role;
import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.ApplicationStatus;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.event.ApplicationRejectedEvent;
import com.antigravity.scriptcast.domain.event.ApplicationShortlistedEvent;
import com.antigravity.scriptcast.domain.event.ApplicationSubmittedEvent;
import com.antigravity.scriptcast.persistence.repository.ApplicationRepository;
import com.antigravity.scriptcast.persistence.repository.RoleRepository;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.application.dto.ApplicationCreateRequest;
import com.antigravity.scriptcast.service.application.dto.BulkShortlistRequest;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.StateMachineValidator;
import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.DuplicateApplicationException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public Application apply(UUID actorId, UUID roleId, ApplicationCreateRequest request) {
        if (applicationRepository.existsByActorIdAndRoleId(actorId, roleId)) {
            throw new DuplicateApplicationException("You have already applied for this role");
        }

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));

        if (role.getStatus() != RoleStatus.OPEN_FOR_APPLICATIONS) {
            throw new ConflictException("Role is not open for applications");
        }

        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", actorId));

        Application application = new Application(actor, role, request.coverNote());
        Application saved = applicationRepository.save(application);

        auditService.log(actorId, "Application", saved.getId(), AuditAction.CREATE, null, saved);
        eventPublisher.publishEvent(ApplicationSubmittedEvent.of(
                saved.getId(), actorId, roleId, role.getRoleName(), actor.getName()));
        return saved;
    }

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public Application withdraw(UUID applicationId, UUID actorId) {
        Application app = getAndVerifyOwnership(applicationId, actorId);
        StateMachineValidator.assertValidTransition(app.getStatus(), ApplicationStatus.WITHDRAWN);
        app.setStatus(ApplicationStatus.WITHDRAWN);
        return applicationRepository.save(app);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR')")
    public void bulkShortlist(BulkShortlistRequest request, UUID coordinatorId) {
        List<Application> applications = applicationRepository.findAllByIdIn(request.applicationIds());
        for (Application app : applications) {
            StateMachineValidator.assertValidTransition(app.getStatus(), ApplicationStatus.SHORTLISTED);
            ApplicationStatus before = app.getStatus();
            app.setStatus(ApplicationStatus.SHORTLISTED);
            applicationRepository.save(app);
            auditService.log(coordinatorId, "Application", app.getId(), AuditAction.UPDATE,
                    "status:" + before, "status:SHORTLISTED");
            eventPublisher.publishEvent(ApplicationShortlistedEvent.of(
                    app.getId(), app.getActor().getId(), app.getRole().getId(),
                    app.getRole().getRoleName()));
        }
    }

    @Transactional
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR')")
    public Application reject(UUID applicationId, UUID coordinatorId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
        StateMachineValidator.assertValidTransition(app.getStatus(), ApplicationStatus.REJECTED);
        ApplicationStatus before = app.getStatus();
        app.setStatus(ApplicationStatus.REJECTED);
        Application saved = applicationRepository.save(app);
        auditService.log(coordinatorId, "Application", applicationId, AuditAction.UPDATE,
                "status:" + before, "status:REJECTED");
        eventPublisher.publishEvent(ApplicationRejectedEvent.of(
                applicationId, app.getActor().getId(), app.getRole().getId(),
                app.getRole().getRoleName()));
        return saved;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ACTOR') or (hasAnyRole('CASTING_COORDINATOR','DIRECTOR') and #actorId == authentication.principal.userId)")
    public Page<Application> getActorApplications(UUID actorId, Pageable pageable) {
        return applicationRepository.findByActorId(actorId, pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR', 'WRITER')")
    public Page<Application> getRoleApplications(UUID roleId, Pageable pageable) {
        return applicationRepository.findByRoleId(roleId, pageable);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public List<Application> compareApplications(UUID roleId, List<UUID> appIds) {
        if (appIds.size() > 4) {
            throw new ConflictException("Cannot compare more than 4 applications at once");
        }
        return applicationRepository.findAllByIdIn(appIds);
    }

    private Application getAndVerifyOwnership(UUID applicationId, UUID actorId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
        if (!app.getActor().getId().equals(actorId)) {
            throw new AccessDeniedException("You do not own this application");
        }
        return app;
    }
}
