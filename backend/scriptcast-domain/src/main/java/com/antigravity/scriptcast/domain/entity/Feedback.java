package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.FeedbackStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "feedback")
@SQLRestriction("deleted_at IS NULL")
public class Feedback extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "audition_id", nullable = false)
    private Audition audition;

    @Embedded
    private FeedbackRatings ratings;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String comments;

    @Lob
    @Column(name = "director_rationale", columnDefinition = "TEXT")
    private String directorRationale;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeedbackStatus status = FeedbackStatus.PENDING;

    @Column(name = "visible_to_actor", nullable = false)
    private boolean visibleToActor = false;

    public Feedback(Audition audition) {
        this.audition = audition;
        this.status = FeedbackStatus.PENDING;
        this.visibleToActor = false;
    }
}
