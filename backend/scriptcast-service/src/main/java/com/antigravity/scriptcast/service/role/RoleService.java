package com.antigravity.scriptcast.service.role;

import com.antigravity.scriptcast.domain.entity.*;
import com.antigravity.scriptcast.domain.enums.*;
import com.antigravity.scriptcast.domain.event.*;
import com.antigravity.scriptcast.persistence.repository.*;
import com.antigravity.scriptcast.service.role.dto.RoleCreateRequest;
import com.antigravity.scriptcast.service.role.dto.RoleUpdateRequest;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.StateMachineValidator;
import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final ScriptRepository scriptRepository;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    // ─── Create ──────────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public Role createRole(UUID scriptId, UUID directorId, RoleCreateRequest request) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new ResourceNotFoundException("Script", scriptId));

        if (script.getStatus() == ScriptStatus.ARCHIVED) {
            throw new ConflictException("Cannot add roles to an archived script.");
        }
        if (!script.getAuthor().getId().equals(directorId)) {
            throw new AccessDeniedException("Only the script author can define roles.");
        }

        Role role = new Role(script, request.roleName());
        role.setDescription(request.description());
        role.setVisibility(request.visibility());
        applyRequirements(role, request.ageMin(), request.ageMax(),
                request.genderSpecification(), request.requiredSkills(),
                request.sceneCount(), request.characterNotes());

        Role saved = roleRepository.save(role);
        auditService.log(directorId, "Role", saved.getId(), AuditAction.CREATE, null, saved);
        return saved;
    }

    // ─── Read ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @Cacheable(value = "roles", key = "#roleId")
    public Role getRole(UUID roleId) {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "roles:public", key = "'page:' + #pageable.pageNumber")
    public Page<Role> listPublicOpenRoles(Pageable pageable) {
        return roleRepository.findPublicOpenRoles(pageable);
    }

    @Transactional(readOnly = true)
    public Page<Role> listRolesByScript(UUID scriptId, Pageable pageable) {
        return roleRepository.findByScriptId(scriptId, pageable);
    }

    // ─── Update ──────────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public Role updateRole(UUID roleId, UUID directorId, RoleUpdateRequest request) {
        Role role = getRole(roleId);
        assertIsScriptAuthor(role, directorId);

        Role before = snapshotRole(role);

        if (request.roleName() != null)           role.setRoleName(request.roleName());
        if (request.description() != null)         role.setDescription(request.description());
        if (request.visibility() != null)          role.setVisibility(request.visibility());
        if (request.ageMin() != null || request.ageMax() != null
                || request.requiredSkills() != null || request.genderSpecification() != null
                || request.sceneCount() != null || request.characterNotes() != null) {
            applyRequirements(role,
                    request.ageMin(), request.ageMax(),
                    request.genderSpecification(), request.requiredSkills(),
                    request.sceneCount(), request.characterNotes());
        }

        // Status transition requested separately — guarded by state machine
        if (request.status() != null && !request.status().equals(role.getStatus())) {
            transitionStatus(roleId, directorId, request.status());
            return roleRepository.findById(roleId).orElseThrow();
        }

        Role saved = roleRepository.save(role);
        auditService.log(directorId, "Role", roleId, AuditAction.UPDATE, before, saved);
        return saved;
    }

    // ─── Status transitions ──────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public Role transitionStatus(UUID roleId, UUID directorId, RoleStatus newStatus) {
        Role role = getRole(roleId);
        assertIsScriptAuthor(role, directorId);
        StateMachineValidator.assertValidTransition(role.getStatus(), newStatus);

        RoleStatus before = role.getStatus();
        role.setStatus(newStatus);

        // When PUBLIC is set as visibility alongside OPEN_FOR_APPLICATIONS → generate URL
        if (newStatus == RoleStatus.OPEN_FOR_APPLICATIONS
                && role.getVisibility() == RoleVisibility.PUBLIC
                && role.getPublicCastingUrl() == null) {
            role.setPublicCastingUrl("/cast/" + role.getId());
        }

        Role saved = roleRepository.save(role);
        auditService.log(directorId, "Role", roleId, AuditAction.UPDATE,
                "status:" + before, "status:" + newStatus);

        handleStatusSideEffects(saved, before, directorId);
        return saved;
    }

    // ─── Clone ───────────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER')")
    public Role cloneRole(UUID roleId, UUID directorId) {
        Role source = getRole(roleId);
        assertIsScriptAuthor(source, directorId);

        Role clone = new Role(source.getScript(), source.getRoleName() + " (Copy)");
        clone.setDescription(source.getDescription());
        clone.setVisibility(source.getVisibility());
        clone.setStatus(RoleStatus.DEFINED);

        if (source.getRequirements() != null) {
            RoleRequirements r = source.getRequirements();
            clone.setRequirements(new RoleRequirements(
                    r.ageMin(), r.ageMax(), r.genderSpecification(),
                    r.requiredSkills() != null ? new java.util.HashSet<>(r.requiredSkills()) : null,
                    r.sceneCount(), r.characterNotes()
            ));
        }

        Role saved = roleRepository.save(clone);
        auditService.log(directorId, "Role", saved.getId(), AuditAction.CREATE, null, saved);
        log.info("Cloned role {} -> {}", roleId, saved.getId());
        return saved;
    }

    // ─── Soft delete ─────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'WRITER', 'ADMIN')")
    public void deleteRole(UUID roleId, UUID directorId) {
        Role role = getRole(roleId);
        assertIsScriptAuthor(role, directorId);
        role.softDelete();
        roleRepository.save(role);
        auditService.log(directorId, "Role", roleId, AuditAction.DELETE, role, null);
    }

    // ─── Side effects ────────────────────────────────────────────────────────

    private void handleStatusSideEffects(Role role, RoleStatus previous, UUID actorId) {
        switch (role.getStatus()) {
            case PUBLISHED -> eventPublisher.publishEvent(
                    RolePublishedEvent.of(role.getId(), role.getScript().getId(), role.getRoleName()));

            case FILLED -> {
                eventPublisher.publishEvent(
                        RoleFilledEvent.of(role.getId(), actorId));
                // Auto-transition all remaining non-selected applications to NOT_SELECTED
                List<Application> openApps = applicationRepository
                        .findOpenApplicationsByRole(role.getId());
                openApps.forEach(app -> {
                    app.setStatus(ApplicationStatus.NOT_SELECTED);
                    applicationRepository.save(app);
                    log.debug("Auto-closed application {} on role fill", app.getId());
                });
                log.info("Role {} filled — auto-closed {} applications", role.getId(), openApps.size());
            }

            case CANCELLED -> {
                eventPublisher.publishEvent(
                        RoleCancelledEvent.of(role.getId(), role.getRoleName()));
                log.info("Role {} cancelled", role.getId());
            }

            default -> { /* no side effects */ }
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void applyRequirements(Role role, Integer ageMin, Integer ageMax,
                                   String gender, java.util.Set<String> skills,
                                   Integer sceneCount, String notes) {
        RoleRequirements existing = role.getRequirements();
        role.setRequirements(new RoleRequirements(
                ageMin   != null ? ageMin   : (existing != null ? existing.ageMin() : null),
                ageMax   != null ? ageMax   : (existing != null ? existing.ageMax() : null),
                gender   != null ? gender   : (existing != null ? existing.genderSpecification() : null),
                skills   != null ? skills   : (existing != null ? existing.requiredSkills() : null),
                sceneCount != null ? sceneCount : (existing != null ? existing.sceneCount() : null),
                notes    != null ? notes    : (existing != null ? existing.characterNotes() : null)
        ));
    }

    private void assertIsScriptAuthor(Role role, UUID userId) {
        if (!role.getScript().getAuthor().getId().equals(userId)) {
            throw new AccessDeniedException("Only the script author can modify roles.");
        }
    }

    private Role snapshotRole(Role r) {
        Role snap = new Role();
        snap.setRoleName(r.getRoleName());
        snap.setStatus(r.getStatus());
        snap.setVisibility(r.getVisibility());
        return snap;
    }
}
