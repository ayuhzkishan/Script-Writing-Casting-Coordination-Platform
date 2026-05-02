package com.antigravity.scriptcast.service.script;

import com.antigravity.scriptcast.domain.entity.*;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.domain.enums.CollaboratorPermission;
import com.antigravity.scriptcast.domain.enums.ScriptStatus;
import com.antigravity.scriptcast.domain.event.ScriptUpdatedEvent;
import com.antigravity.scriptcast.persistence.repository.*;
import com.antigravity.scriptcast.service.script.dto.*;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.StateMachineValidator;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import com.github.difflib.DiffUtils;
import com.github.difflib.patch.Patch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ScriptService {

    private final ScriptRepository scriptRepository;
    private final ScriptVersionRepository scriptVersionRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public Script createScript(UUID authorId, ScriptCreateRequest request) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        Script script = new Script(request.title(), request.content(), author);
        if (request.tags() != null) script.getTags().addAll(request.tags());
        Script saved = scriptRepository.save(script);

        // Create initial version
        createVersion(saved, request.content(), "Initial version", author);
        auditService.log(authorId, "Script", saved.getId(), AuditAction.CREATE, null, saved);
        return saved;
    }

    @Transactional(readOnly = true)
    public Script getScript(UUID scriptId, UUID requestingUserId) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new ResourceNotFoundException("Script", scriptId));
        assertCanRead(script, requestingUserId);
        return script;
    }

    @Transactional
    public Script updateScript(UUID scriptId, UUID userId, ScriptUpdateRequest request) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new ResourceNotFoundException("Script", scriptId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        assertCanEdit(script, userId);
        Script before = copyScript(script);

        boolean contentChanged = request.content() != null && !request.content().equals(script.getContent());

        if (request.title() != null) script.setTitle(request.title());
        if (request.content() != null) script.setContent(request.content());
        if (request.tags() != null) {
            script.getTags().clear();
            script.getTags().addAll(request.tags());
        }

        if (contentChanged) {
            createVersion(script, request.content(), request.commitMessage(), user);
        }

        Script saved = scriptRepository.save(script);
        auditService.log(userId, "Script", scriptId, AuditAction.UPDATE, before, saved);

        if (contentChanged) {
            eventPublisher.publishEvent(
                    ScriptUpdatedEvent.of(scriptId, userId, saved.getCurrentVersionNumber()));
        }
        return saved;
    }

    @Transactional
    public Script transitionStatus(UUID scriptId, UUID userId, ScriptStatus newStatus) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new ResourceNotFoundException("Script", scriptId));
        assertIsAuthor(script, userId);

        StateMachineValidator.assertValidTransition(script.getStatus(), newStatus);
        ScriptStatus before = script.getStatus();
        script.setStatus(newStatus);
        Script saved = scriptRepository.save(script);
        auditService.log(userId, "Script", scriptId, AuditAction.UPDATE,
                "status:" + before, "status:" + newStatus);
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<Script> getUserScripts(UUID userId, Pageable pageable) {
        return scriptRepository.findByAuthorId(userId, pageable);
    }

    @Transactional
    public ScriptVersion revertToVersion(UUID scriptId, Integer targetVersion, UUID userId) {
        Script script = scriptRepository.findById(scriptId)
                .orElseThrow(() -> new ResourceNotFoundException("Script", scriptId));
        assertCanEdit(script, userId);

        ScriptVersion target = scriptVersionRepository
                .findByScriptIdAndVersionNumber(scriptId, targetVersion)
                .orElseThrow(() -> new ResourceNotFoundException("ScriptVersion not found: " + targetVersion));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        script.setContent(target.getContentSnapshot());
        return createVersion(script, target.getContentSnapshot(),
                "Reverted to version " + targetVersion, user);
    }

    private ScriptVersion createVersion(Script script, String newContent, String message, User createdBy) {
        String previousContent = "";
        ScriptVersion latest = scriptVersionRepository
                .findTopByScriptIdOrderByVersionNumberDesc(script.getId()).orElse(null);
        if (latest != null) previousContent = latest.getContentSnapshot();

        String delta = computeDiff(previousContent, newContent);
        int nextVersion = (script.getCurrentVersionNumber() == null ? 0 : script.getCurrentVersionNumber()) + 1;

        ScriptVersion version = new ScriptVersion(script, nextVersion, newContent, delta, message, createdBy);
        script.setCurrentVersionNumber(nextVersion);
        scriptRepository.save(script);
        return scriptVersionRepository.save(version);
    }

    private String computeDiff(String original, String revised) {
        try {
            List<String> origLines = Arrays.asList(original.split("\n"));
            List<String> revLines = Arrays.asList(revised.split("\n"));
            Patch<String> patch = DiffUtils.diff(origLines, revLines);
            return patch.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private void assertCanRead(Script script, UUID userId) {
        if (script.getStatus() == ScriptStatus.PUBLISHED) return;
        if (script.getAuthor().getId().equals(userId)) return;
        if (scriptRepository.isCollaborator(script.getId(), userId)) return;
        throw new AccessDeniedException("You do not have access to this script");
    }

    private void assertCanEdit(Script script, UUID userId) {
        if (script.getAuthor().getId().equals(userId)) return;
        throw new AccessDeniedException("Only the script author can edit this script");
    }

    private void assertIsAuthor(Script script, UUID userId) {
        if (!script.getAuthor().getId().equals(userId)) {
            throw new AccessDeniedException("Only the script author can perform this action");
        }
    }

    private Script copyScript(Script s) {
        Script copy = new Script();
        copy.setTitle(s.getTitle());
        copy.setStatus(s.getStatus());
        return copy;
    }
}
