package com.antigravity.scriptcast.notification;

import com.antigravity.scriptcast.domain.enums.NotificationEventType;
import com.antigravity.scriptcast.domain.event.*;
import com.antigravity.scriptcast.persistence.repository.ApplicationRepository;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.notification.NotificationService;
import com.antigravity.scriptcast.websocket.RealtimePushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Listens to domain events published via ApplicationEventPublisher and
 * creates Notification entities + pushes real-time updates.
 *
 * All listeners run AFTER the originating transaction commits,
 * guaranteeing notifications are never created for rolled-back operations.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DomainEventListener {

    private final NotificationService notificationService;
    private final RealtimePushService realtimePushService;
    private final UserRepository userRepository;
    private final ApplicationRepository applicationRepository;

    // ── Application events ────────────────────────────────────────────────────

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onApplicationSubmitted(ApplicationSubmittedEvent event) {
        log.debug("Handling ApplicationSubmittedEvent: {}", event.applicationId());
        // Notify the actor
        Map<String, Object> payload = Map.of(
                "applicationId", event.applicationId().toString(),
                "roleId", event.roleId().toString(),
                "roleName", event.roleName()
        );
        var notif = notificationService.createAndSend(
                event.actorId(),
                NotificationEventType.APPLICATION_RECEIVED,
                payload
        );
        realtimePushService.pushNotification(event.actorId(), toWsPayload(notif.getId(), NotificationEventType.APPLICATION_RECEIVED, payload));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onApplicationShortlisted(ApplicationShortlistedEvent event) {
        log.debug("Handling ApplicationShortlistedEvent: {}", event.applicationId());
        Map<String, Object> payload = Map.of(
                "applicationId", event.applicationId().toString(),
                "roleId", event.roleId().toString(),
                "roleName", event.roleName()
        );
        var notif = notificationService.createAndSend(
                event.actorId(),
                NotificationEventType.APPLICATION_SHORTLISTED,
                payload
        );
        realtimePushService.pushNotification(event.actorId(), toWsPayload(notif.getId(), NotificationEventType.APPLICATION_SHORTLISTED, payload));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onApplicationRejected(ApplicationRejectedEvent event) {
        log.debug("Handling ApplicationRejectedEvent: {}", event.applicationId());
        Map<String, Object> payload = Map.of(
                "applicationId", event.applicationId().toString(),
                "roleId", event.roleId().toString(),
                "roleName", event.roleName()
        );
        var notif = notificationService.createAndSend(
                event.actorId(),
                NotificationEventType.APPLICATION_REJECTED,
                payload
        );
        realtimePushService.pushNotification(event.actorId(), toWsPayload(notif.getId(), NotificationEventType.APPLICATION_REJECTED, payload));
    }

    // ── Audition events ───────────────────────────────────────────────────────

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAuditionScheduled(AuditionScheduledEvent event) {
        log.debug("Handling AuditionScheduledEvent: {}", event.auditionId());
        Map<String, Object> payload = Map.of(
                "auditionId", event.auditionId().toString(),
                "slotId", event.slotId().toString()
        );
        var notif = notificationService.createAndSend(
                event.actorId(),
                NotificationEventType.AUDITION_SCHEDULED,
                payload
        );
        realtimePushService.pushNotification(event.actorId(), toWsPayload(notif.getId(), NotificationEventType.AUDITION_SCHEDULED, payload));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAuditionResultRecorded(AuditionResultRecordedEvent event) {
        log.debug("Handling AuditionResultRecordedEvent: {}", event.auditionId());
        Map<String, Object> payload = Map.of(
                "auditionId", event.auditionId().toString(),
                "result", event.result()
        );
        var notif = notificationService.createAndSend(
                event.actorId(),
                NotificationEventType.AUDITION_RESULT_RECORDED,
                payload
        );
        realtimePushService.pushNotification(event.actorId(), toWsPayload(notif.getId(), NotificationEventType.AUDITION_RESULT_RECORDED, payload));
    }

    // ── Role events ───────────────────────────────────────────────────────────

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRoleFilled(RoleFilledEvent event) {
        log.debug("Handling RoleFilledEvent: {}", event.roleId());
        // Find all actors who applied to this role and notify NOT_SELECTED ones
        List<UUID> affectedActors = applicationRepository
                .findByRoleId(event.roleId(), org.springframework.data.domain.Pageable.unpaged())
                .getContent()
                .stream()
                .filter(a -> a.getStatus() == com.antigravity.scriptcast.domain.enums.ApplicationStatus.NOT_SELECTED)
                .map(a -> a.getActor().getId())
                .toList();

        Map<String, Object> payload = Map.of("roleId", event.roleId().toString());
        notificationService.bulkCreate(affectedActors, NotificationEventType.ROLE_FILLED, payload);

        affectedActors.forEach(actorId ->
                realtimePushService.pushNotification(actorId, toWsPayload(null, NotificationEventType.ROLE_FILLED, payload)));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRoleCancelled(RoleCancelledEvent event) {
        log.debug("Handling RoleCancelledEvent: {}", event.roleId());
        // Notify all applicants for this role
        List<UUID> actorIds = applicationRepository
                .findByRoleId(event.roleId(), org.springframework.data.domain.Pageable.unpaged())
                .getContent()
                .stream()
                .map(a -> a.getActor().getId())
                .toList();

        Map<String, Object> payload = Map.of(
                "roleId", event.roleId().toString(),
                "roleName", event.roleName()
        );
        notificationService.bulkCreate(actorIds, NotificationEventType.ROLE_FILLED, payload);

        actorIds.forEach(actorId ->
                realtimePushService.pushNotification(actorId, toWsPayload(null, NotificationEventType.ROLE_FILLED, payload)));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRolePublished(RolePublishedEvent event) {
        log.info("Role published: {} ({})", event.roleName(), event.roleId());
        // Optionally: notify subscribed actors. For now just log.
    }

    // ── Script events ─────────────────────────────────────────────────────────

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onScriptUpdated(ScriptUpdatedEvent event) {
        log.info("Script {} updated to version {}", event.scriptId(), event.newVersionNumber());
        // Could notify collaborators — extension point
    }

    // ── Feedback events ───────────────────────────────────────────────────────

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onFeedbackPublished(FeedbackPublishedEvent event) {
        log.debug("Handling FeedbackPublishedEvent: {}", event.feedbackId());
        Map<String, Object> payload = Map.of(
                "feedbackId", event.feedbackId().toString(),
                "auditionId", event.auditionId().toString()
        );
        var notif = notificationService.createAndSend(
                event.actorId(),
                NotificationEventType.FEEDBACK_PUBLISHED,
                payload
        );
        realtimePushService.pushNotification(event.actorId(), toWsPayload(notif.getId(), NotificationEventType.FEEDBACK_PUBLISHED, payload));
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Map<String, Object> toWsPayload(UUID notificationId, NotificationEventType type, Map<String, Object> data) {
        return Map.of(
                "notificationId", notificationId != null ? notificationId.toString() : "",
                "type", type.name(),
                "data", data
        );
    }
}
