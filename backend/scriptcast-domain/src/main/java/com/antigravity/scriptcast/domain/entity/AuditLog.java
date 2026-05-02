package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.AuditAction;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "actor_id", nullable = false)
    private UUID actorId;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private String entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditAction action;

    @Lob
    @Column(name = "before_state", columnDefinition = "TEXT")
    private String before;

    @Lob
    @Column(name = "after_state", columnDefinition = "TEXT")
    private String after;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant timestamp;
}
