package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.AuditionResult;
import com.antigravity.scriptcast.domain.enums.AuditionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "auditions")
@SQLRestriction("deleted_at IS NULL")
public class Audition extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "slot_id", nullable = false)
    private AuditionSlot slot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditionStatus status = AuditionStatus.SCHEDULED;

    @Enumerated(EnumType.STRING)
    private AuditionResult result;

    @Column(name = "actor_confirmed")
    private boolean actorConfirmed = false;

    @OneToOne(mappedBy = "audition", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Feedback feedback;

    public Audition(Application application, AuditionSlot slot) {
        this.application = application;
        this.slot = slot;
        this.status = AuditionStatus.SCHEDULED;
    }
}
