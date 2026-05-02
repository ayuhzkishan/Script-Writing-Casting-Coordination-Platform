package com.antigravity.scriptcast.service.audition;

import com.antigravity.scriptcast.domain.entity.*;
import com.antigravity.scriptcast.domain.enums.*;
import com.antigravity.scriptcast.domain.event.AuditionResultRecordedEvent;
import com.antigravity.scriptcast.domain.event.AuditionScheduledEvent;
import com.antigravity.scriptcast.persistence.repository.*;
import com.antigravity.scriptcast.service.audition.dto.*;
import com.antigravity.scriptcast.service.shared.AuditService;
import com.antigravity.scriptcast.service.shared.StateMachineValidator;
import com.antigravity.scriptcast.service.shared.exception.ConflictException;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditionService {

    private final AuditionRepository auditionRepository;
    private final AuditionSlotRepository auditionSlotRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    // ─── Slot management ─────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public AuditionSlot createSlot(UUID coordinatorId, SlotCreateRequest request) {
        User coordinator = userRepository.findById(coordinatorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", coordinatorId));

        AuditionSlot slot = new AuditionSlot(
                coordinator,
                request.date(),
                request.time(),
                request.durationMinutes(),
                request.location(),
                request.virtualLink(),
                request.maxActors()
        );
        AuditionSlot saved = auditionSlotRepository.save(slot);
        auditService.log(coordinatorId, "AuditionSlot", saved.getId(), AuditAction.CREATE, null, saved);
        return saved;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'DIRECTOR', 'ADMIN')")
    public Page<AuditionSlot> listUpcomingSlots(Pageable pageable) {
        return auditionSlotRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<AuditionSlot> listOpenSlots() {
        return auditionSlotRepository.findUpcomingOpenSlots(LocalDate.now());
    }

    // ─── Actor assignment — SERIALIZABLE to prevent double-booking ───────────

    @Transactional(isolation = Isolation.SERIALIZABLE)
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public Audition assignActorToSlot(UUID coordinatorId, AuditionAssignRequest request) {
        Application application = applicationRepository.findById(request.applicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application", request.applicationId()));

        AuditionSlot slot = auditionSlotRepository.findById(request.slotId())
                .orElseThrow(() -> new ResourceNotFoundException("AuditionSlot", request.slotId()));

        // Guard: application must be SHORTLISTED
        if (application.getStatus() != ApplicationStatus.SHORTLISTED) {
            throw new ConflictException(
                    "Application must be SHORTLISTED before scheduling an audition. Current: "
                    + application.getStatus());
        }

        // Guard: slot must be OPEN and not full
        if (slot.getStatus() != SlotStatus.OPEN) {
            throw new ConflictException("Slot is not open. Status: " + slot.getStatus());
        }
        if (slot.isFull()) {
            throw new ConflictException("Slot is at full capacity (" + slot.getMaxActors() + " actors).");
        }

        // Guard: no existing audition for this application
        if (auditionRepository.findByApplicationId(application.getId()).isPresent()) {
            throw new ConflictException("An audition already exists for this application.");
        }

        // Conflict detection: actor must not have another audition at the same time
        UUID actorId = application.getActor().getId();
        LocalTime slotEnd = slot.getTime().plusMinutes(slot.getDurationMinutes());
        boolean hasConflict = auditionSlotRepository.hasActorConflict(
                actorId, slot.getDate(), slot.getTime(), slotEnd);
        if (hasConflict) {
            throw new ConflictException("Actor already has a conflicting audition at this time.");
        }

        // Create audition
        Audition audition = new Audition(application, slot);
        Audition saved = auditionRepository.save(audition);

        // Update slot booking count and mark FULL if needed
        slot.setCurrentBookings(slot.getCurrentBookings() + 1);
        if (slot.isFull()) slot.setStatus(SlotStatus.FULL);
        auditionSlotRepository.save(slot);

        // Transition application status
        application.setStatus(ApplicationStatus.AUDITION_SCHEDULED);
        applicationRepository.save(application);

        auditService.log(coordinatorId, "Audition", saved.getId(), AuditAction.CREATE, null, saved);
        eventPublisher.publishEvent(AuditionScheduledEvent.of(saved.getId(), actorId, slot.getId()));

        log.info("Audition {} created for actor {} in slot {}", saved.getId(), actorId, slot.getId());
        return saved;
    }

    // ─── Actor confirms attendance ────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('ACTOR')")
    public Audition confirmAttendance(UUID auditionId, UUID actorId) {
        Audition audition = getAndVerifyActorOwnership(auditionId, actorId);
        if (audition.getStatus() != AuditionStatus.SCHEDULED) {
            throw new ConflictException("Can only confirm a SCHEDULED audition.");
        }
        audition.setActorConfirmed(true);
        return auditionRepository.save(audition);
    }

    // ─── Reschedule ──────────────────────────────────────────────────────────

    @Transactional(isolation = Isolation.SERIALIZABLE)
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public Audition reschedule(UUID auditionId, UUID coordinatorId, RescheduleRequest request) {
        Audition audition = auditionRepository.findById(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Audition", auditionId));

        if (audition.getStatus() != AuditionStatus.SCHEDULED) {
            throw new ConflictException("Can only reschedule a SCHEDULED audition.");
        }

        AuditionSlot newSlot = auditionSlotRepository.findById(request.newSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("AuditionSlot", request.newSlotId()));

        if (newSlot.getStatus() != SlotStatus.OPEN || newSlot.isFull()) {
            throw new ConflictException("Target slot is not available.");
        }

        // Release old slot
        AuditionSlot oldSlot = audition.getSlot();
        oldSlot.setCurrentBookings(Math.max(0, oldSlot.getCurrentBookings() - 1));
        if (oldSlot.getStatus() == SlotStatus.FULL) oldSlot.setStatus(SlotStatus.OPEN);
        auditionSlotRepository.save(oldSlot);

        // Assign new slot
        audition.setSlot(newSlot);
        audition.setActorConfirmed(false);
        newSlot.setCurrentBookings(newSlot.getCurrentBookings() + 1);
        if (newSlot.isFull()) newSlot.setStatus(SlotStatus.FULL);
        auditionSlotRepository.save(newSlot);

        Audition saved = auditionRepository.save(audition);
        auditService.log(coordinatorId, "Audition", auditionId, AuditAction.UPDATE,
                "slotId:" + oldSlot.getId(), "slotId:" + newSlot.getId());

        eventPublisher.publishEvent(
                AuditionScheduledEvent.of(saved.getId(), audition.getApplication().getActor().getId(), newSlot.getId()));
        return saved;
    }

    // ─── Cancel ──────────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasAnyRole('CASTING_COORDINATOR', 'ACTOR')")
    public Audition cancel(UUID auditionId, UUID cancelledBy) {
        Audition audition = auditionRepository.findById(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Audition", auditionId));
        StateMachineValidator.assertValidTransition(audition.getStatus(), AuditionStatus.CANCELLED);

        AuditionStatus before = audition.getStatus();
        audition.setStatus(AuditionStatus.CANCELLED);

        // Release slot booking
        AuditionSlot slot = audition.getSlot();
        slot.setCurrentBookings(Math.max(0, slot.getCurrentBookings() - 1));
        if (slot.getStatus() == SlotStatus.FULL) slot.setStatus(SlotStatus.OPEN);
        auditionSlotRepository.save(slot);

        // Revert application to SHORTLISTED
        Application app = audition.getApplication();
        app.setStatus(ApplicationStatus.SHORTLISTED);
        applicationRepository.save(app);

        Audition saved = auditionRepository.save(audition);
        auditService.log(cancelledBy, "Audition", auditionId, AuditAction.UPDATE,
                "status:" + before, "status:CANCELLED");
        return saved;
    }

    // ─── Record result ────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('DIRECTOR')")
    public Audition recordResult(UUID auditionId, UUID directorId, AuditionResultRequest request) {
        Audition audition = auditionRepository.findById(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Audition", auditionId));

        // Audition must be COMPLETED to record result
        if (audition.getStatus() != AuditionStatus.COMPLETED
                && audition.getStatus() != AuditionStatus.IN_PROGRESS) {
            // Auto-advance to COMPLETED if still IN_PROGRESS/SCHEDULED
            audition.setStatus(AuditionStatus.COMPLETED);
        }

        AuditionResult before = audition.getResult();
        audition.setResult(request.result());
        Audition saved = auditionRepository.save(audition);

        // Transition the application
        Application app = audition.getApplication();
        app.setStatus(ApplicationStatus.AUDITION_ATTENDED);
        applicationRepository.save(app);

        auditService.log(directorId, "Audition", auditionId, AuditAction.UPDATE,
                "result:" + before, "result:" + request.result());
        eventPublisher.publishEvent(
                AuditionResultRecordedEvent.of(auditionId,
                        audition.getApplication().getActor().getId(),
                        request.result().name()));
        return saved;
    }

    // ─── Mark no-show ────────────────────────────────────────────────────────

    @Transactional
    @PreAuthorize("hasRole('CASTING_COORDINATOR')")
    public Audition markNoShow(UUID auditionId, UUID coordinatorId) {
        Audition audition = auditionRepository.findById(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Audition", auditionId));
        StateMachineValidator.assertValidTransition(audition.getStatus(), AuditionStatus.NO_SHOW);
        audition.setStatus(AuditionStatus.NO_SHOW);
        Audition saved = auditionRepository.save(audition);
        auditService.log(coordinatorId, "Audition", auditionId, AuditAction.UPDATE,
                null, "status:NO_SHOW");
        return saved;
    }

    // ─── Queries ─────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ACTOR')")
    public List<Audition> getMyUpcomingAuditions(UUID actorId) {
        return auditionRepository.findUpcomingForActor(actorId);
    }

    @Transactional(readOnly = true)
    public List<Audition> getSlotAuditions(UUID slotId) {
        return auditionRepository.findActiveBySlot(slotId);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Audition getAndVerifyActorOwnership(UUID auditionId, UUID actorId) {
        Audition audition = auditionRepository.findById(auditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Audition", auditionId));
        if (!audition.getApplication().getActor().getId().equals(actorId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "This audition does not belong to you.");
        }
        return audition;
    }
}
