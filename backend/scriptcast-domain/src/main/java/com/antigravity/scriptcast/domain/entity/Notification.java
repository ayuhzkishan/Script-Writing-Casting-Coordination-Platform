package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.DeliveryStatus;
import com.antigravity.scriptcast.domain.enums.NotificationEventType;
import com.antigravity.scriptcast.domain.enums.NotificationStatus;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "notifications")
@SQLRestriction("deleted_at IS NULL")
public class Notification extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private NotificationEventType eventType;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> payload = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status = NotificationStatus.UNREAD;

    @Enumerated(EnumType.STRING)
    @Column(name = "email_status", nullable = false)
    private DeliveryStatus emailStatus = DeliveryStatus.PENDING;

    @Column(name = "sent_at")
    private Instant sentAt;

    public Notification(User recipient, NotificationEventType eventType, Map<String, Object> payload) {
        this.recipient = recipient;
        this.eventType = eventType;
        this.payload = payload;
        this.status = NotificationStatus.UNREAD;
        this.emailStatus = DeliveryStatus.PENDING;
    }
}
