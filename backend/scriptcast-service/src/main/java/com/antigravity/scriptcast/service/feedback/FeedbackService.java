package com.antigravity.scriptcast.service.feedback;

import com.antigravity.scriptcast.domain.entity.Audition;
import com.antigravity.scriptcast.domain.entity.Feedback;
import com.antigravity.scriptcast.domain.entity.FeedbackRatings;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.domain.enums.FeedbackStatus;
import com.antigravity.scriptcast.domain.event.FeedbackPublishedEvent;
import com.antigravity.scriptcast.persistence.repository.AuditionRepository;
import com.antigravity.scriptcast.persistence.repository.FeedbackRepository;
import com.antigravity.scriptcast.service.feedback.dto.FeedbackCreateRequest;
import com.antigravity.scriptcast.service.feedback.dto.FeedbackUpdateRequest;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.StateMachineValidator;
import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final AuditionRepository auditionRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    // ─── Create / save draft ─────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('DIRECTOR')")
    public Feedback createFeedback(UUID auditionId, UUID directorId, FeedbackCreateRequest request) {
        Audition audition = auditionRepository.findById(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Audition", auditionId));

        if (feedbackRepository.findByAuditionId(auditionId).isPresent()) {
            throw new ConflictException("Feedback already exists for audition " + auditionId);
        }

        Feedback feedback = new Feedback(audition);
        feedback.setRatings(new FeedbackRatings(
                request.performance(), request.physicalFit(), request.range(),
                request.directionResponsiveness(), request.overallImpression()
        ));
        feedback.setComments(request.comments());
        feedback.setDirectorRationale(request.directorRationale());
        feedback.setStatus(request.saveAsDraft() ? FeedbackStatus.DRAFT : FeedbackStatus.SUBMITTED);

        Feedback saved = feedbackRepository.save(feedback);
        auditService.log(directorId, "Feedback", saved.getId(), AuditAction.CREATE, null, saved);
        log.info("Feedback {} created for audition {} [{}]", saved.getId(), auditionId, saved.getStatus());
        return saved;
    }

    // ─── Update (only while PENDING or DRAFT) ────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('DIRECTOR')")
    public Feedback updateFeedback(UUID feedbackId, UUID directorId, FeedbackUpdateRequest request) {
        Feedback feedback = getById(feedbackId);

        if (feedback.getStatus() != FeedbackStatus.PENDING
                && feedback.getStatus() != FeedbackStatus.DRAFT) {
            throw new ConflictException("Cannot edit feedback in status: " + feedback.getStatus());
        }

        FeedbackRatings existing = feedback.getRatings();
        feedback.setRatings(new FeedbackRatings(
                request.performance() != null ? request.performance() : (existing != null ? existing.performance() : 0),
                request.physicalFit() != null ? request.physicalFit() : (existing != null ? existing.physicalFit() : 0),
                request.range() != null ? request.range() : (existing != null ? existing.range() : 0),
                request.directionResponsiveness() != null ? request.directionResponsiveness() : (existing != null ? existing.directionResponsiveness() : 0),
                request.overallImpression() != null ? request.overallImpression() : (existing != null ? existing.overallImpression() : 0)
        ));
        if (request.comments() != null) feedback.setComments(request.comments());
        if (request.directorRationale() != null) feedback.setDirectorRationale(request.directorRationale());

        Feedback saved = feedbackRepository.save(feedback);
        auditService.log(directorId, "Feedback", feedbackId, AuditAction.UPDATE, null, saved);
        return saved;
    }

    // ─── State transitions ────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('DIRECTOR')")
    public Feedback submit(UUID feedbackId, UUID directorId) {
        Feedback feedback = getById(feedbackId);
        StateMachineValidator.assertValidTransition(feedback.getStatus(), FeedbackStatus.SUBMITTED);
        feedback.setStatus(FeedbackStatus.SUBMITTED);
        Feedback saved = feedbackRepository.save(feedback);
        auditService.log(directorId, "Feedback", feedbackId, AuditAction.UPDATE,
                "status:DRAFT", "status:SUBMITTED");
        return saved;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public Feedback validate(UUID feedbackId, UUID validatorId) {
        Feedback feedback = getById(feedbackId);
        StateMachineValidator.assertValidTransition(feedback.getStatus(), FeedbackStatus.VALIDATED);
        feedback.setStatus(FeedbackStatus.VALIDATED);
        Feedback saved = feedbackRepository.save(feedback);
        auditService.log(validatorId, "Feedback", feedbackId, AuditAction.UPDATE,
                "status:SUBMITTED", "status:VALIDATED");
        return saved;
    }

    @Transactional
    @PreAuthorize("hasRole('DIRECTOR')")
    public Feedback publish(UUID feedbackId, UUID directorId, boolean visibleToActor) {
        Feedback feedback = getById(feedbackId);
        StateMachineValidator.assertValidTransition(feedback.getStatus(), FeedbackStatus.PUBLISHED);
        feedback.setStatus(FeedbackStatus.PUBLISHED);
        feedback.setVisibleToActor(visibleToActor);
        Feedback saved = feedbackRepository.save(feedback);
        auditService.log(directorId, "Feedback", feedbackId, AuditAction.UPDATE,
                "status:VALIDATED", "status:PUBLISHED");

        if (visibleToActor) {
            UUID actorId = saved.getAudition().getApplication().getActor().getId();
            eventPublisher.publishEvent(
                    FeedbackPublishedEvent.of(feedbackId, saved.getAudition().getId(), actorId));
            log.info("Feedback {} published and visible to actor {}", feedbackId, actorId);
        }
        return saved;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('DIRECTOR', 'ACTOR')")
    public Feedback dispute(UUID feedbackId, UUID userId) {
        Feedback feedback = getById(feedbackId);
        StateMachineValidator.assertValidTransition(feedback.getStatus(), FeedbackStatus.DISPUTED);
        feedback.setStatus(FeedbackStatus.DISPUTED);
        Feedback saved = feedbackRepository.save(feedback);
        auditService.log(userId, "Feedback", feedbackId, AuditAction.UPDATE, null, "status:DISPUTED");
        return saved;
    }

    // ─── Reads ────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('DIRECTOR', 'CASTING_COORDINATOR')")
    public Feedback getForAudition(UUID auditionId) {
        return feedbackRepository.findByAuditionId(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback for audition", auditionId));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ACTOR')")
    public Feedback getMyFeedback(UUID auditionId, UUID actorId) {
        Feedback fb = feedbackRepository.findByAuditionIdAndVisibleToActorTrueAndStatus(
                        auditionId, FeedbackStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Published feedback for audition", auditionId));

        // Verify actor owns this audition
        if (!fb.getAudition().getApplication().getActor().getId().equals(actorId)) {
            throw new AccessDeniedException("This feedback does not belong to you.");
        }
        return fb;
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Feedback getById(UUID feedbackId) {
        return feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException("Feedback", feedbackId));
    }
}
