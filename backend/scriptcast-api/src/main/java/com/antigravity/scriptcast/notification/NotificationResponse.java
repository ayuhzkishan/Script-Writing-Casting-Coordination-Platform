package com.antigravity.scriptcast.notification;

import com.antigravity.scriptcast.domain.entity.Notification;
import com.antigravity.scriptcast.domain.enums.DeliveryStatus;
import com.antigravity.scriptcast.domain.enums.NotificationEventType;
import com.antigravity.scriptcast.domain.enums.NotificationStatus;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NotificationEventType eventType,
        Map<String, Object> payload,
        NotificationStatus status,
        DeliveryStatus emailStatus,
        Instant createdAt,
        Instant sentAt
) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getEventType(),
                n.getPayload(),
                n.getStatus(),
                n.getEmailStatus(),
                n.getCreatedAt(),
                n.getSentAt()
        );
    }
}
