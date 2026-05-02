package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.SlotStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "audition_slots")
@SQLRestriction("deleted_at IS NULL")
public class AuditionSlot extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "coordinator_id", nullable = false)
    private User coordinator;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime time;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    private String location;

    @Column(name = "virtual_link")
    private String virtualLink;

    @Column(name = "max_actors", nullable = false)
    private Integer maxActors;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status = SlotStatus.OPEN;

    @Column(name = "current_bookings")
    private Integer currentBookings = 0;

    public AuditionSlot(User coordinator, LocalDate date, LocalTime time, Integer durationMinutes,
                        String location, String virtualLink, Integer maxActors) {
        this.coordinator = coordinator;
        this.date = date;
        this.time = time;
        this.durationMinutes = durationMinutes;
        this.location = location;
        this.virtualLink = virtualLink;
        this.maxActors = maxActors;
        this.status = SlotStatus.OPEN;
        this.currentBookings = 0;
    }

    public boolean isFull() {
        return currentBookings >= maxActors;
    }
}
