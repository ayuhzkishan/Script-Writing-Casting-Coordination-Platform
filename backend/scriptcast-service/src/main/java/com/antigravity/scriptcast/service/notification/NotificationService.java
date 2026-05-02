package com.antigravity.scriptcast.service.notification;

import com.antigravity.scriptcast.domain.entity.Notification;
import com.antigravity.scriptcast.domain.entity.User;
import com.antigravity.scriptcast.domain.enums.DeliveryStatus;
import com.antigravity.scriptcast.domain.enums.NotificationEventType;
import com.antigravity.scriptcast.domain.enums.NotificationStatus;
import com.antigravity.scriptcast.persistence.repository.NotificationRepository;
import com.antigravity.scriptcast.persistence.repository.UserRepository;
import com.antigravity.scriptcast.service.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    // ─── Create & dispatch ────────────────────────────────────────────────────

    @Transactional
    public Notification createAndSend(UUID recipientId, NotificationEventType eventType,
                                      Map<String, Object> payload) {
        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() -> new ResourceNotFoundException("User", recipientId));

        Notification notification = new Notification(recipient, eventType, payload);
        Notification saved = notificationRepository.save(notification);

        // Attempt email dispatch asynchronously
        emailService.sendNotificationEmail(recipient.getEmail(), recipient.getName(), eventType, payload);

        log.debug("Notification created: {} for user {}", eventType, recipientId);
        return saved;
    }

    @Transactional
    public void bulkCreate(List<UUID> recipientIds, NotificationEventType eventType,
                           Map<String, Object> payload) {
        recipientIds.forEach(id -> {
            try {
                createAndSend(id, eventType, payload);
            } catch (Exception e) {
                log.warn("Failed to create notification for user {}: {}", id, e.getMessage());
            }
        });
    }

    // ─── Read ─────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<Notification> listForUser(UUID userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public long countUnread(UUID userId) {
        return notificationRepository.countByRecipientIdAndStatus(userId, NotificationStatus.UNREAD);
    }

    // ─── Mark read ────────────────────────────────────────────────────────────

    @Transactional
    public void markRead(UUID notificationId, UUID userId) {
        Notification notif = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        if (!notif.getRecipient().getId().equals(userId)) {
            throw new org.springframework.security.access.AccessDeniedException("Not your notification.");
        }
        notif.setStatus(NotificationStatus.READ);
        notif.setSentAt(Instant.now());
        notificationRepository.save(notif);
    }

    @Transactional
    public int markAllRead(UUID userId) {
        return notificationRepository.markAllReadByRecipient(userId);
    }

    // ─── Email retry (scheduled) ──────────────────────────────────────────────

    @Transactional
    public void retryFailedEmails() {
        List<Notification> failed = notificationRepository
                .findByEmailStatusIn(List.of(DeliveryStatus.FAILED));
        for (Notification n : failed) {
            try {
                emailService.sendNotificationEmail(
                        n.getRecipient().getEmail(), n.getRecipient().getName(),
                        n.getEventType(), n.getPayload());
                n.setEmailStatus(DeliveryStatus.SENT);
            } catch (Exception e) {
                log.warn("Email retry failed for notification {}", n.getId());
            }
            notificationRepository.save(n);
        }
    }
}
