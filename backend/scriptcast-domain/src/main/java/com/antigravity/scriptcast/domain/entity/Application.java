package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
    name = "applications",
    uniqueConstraints = @UniqueConstraint(columnNames = {"actor_id", "role_id"})
)
@SQLRestriction("deleted_at IS NULL")
public class Application extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    @Lob
    @Column(name = "cover_note", columnDefinition = "TEXT")
    private String coverNote;

    @Column(name = "applied_at", nullable = false)
    private Instant appliedAt = Instant.now();

    @Column(name = "reopen_flag")
    private boolean reopenFlag = false;

    @OneToOne(mappedBy = "application", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Audition audition;

    public Application(User actor, Role role, String coverNote) {
        this.actor = actor;
        this.role = role;
        this.coverNote = coverNote;
        this.status = ApplicationStatus.SUBMITTED;
        this.appliedAt = Instant.now();
    }
}
