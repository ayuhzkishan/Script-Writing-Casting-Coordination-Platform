package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.AuditionSlot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface AuditionSlotRepository extends JpaRepository<AuditionSlot, UUID> {
    Page<AuditionSlot> findByCoordinatorId(UUID coordinatorId, Pageable pageable);

    @Query("""
        SELECT s FROM AuditionSlot s
        WHERE s.date >= :fromDate
        AND s.status = 'OPEN'
        ORDER BY s.date ASC, s.time ASC
    """)
    List<AuditionSlot> findUpcomingOpenSlots(@Param("fromDate") LocalDate fromDate);

    @Query("""
        SELECT COUNT(a) > 0 FROM Audition a
        WHERE a.application.actor.id = :actorId
        AND a.slot.date = :date
        AND ((a.slot.time >= :startTime AND a.slot.time < :endTime)
             OR (a.slot.time < :startTime AND FUNCTION('ADDTIME', a.slot.time, FUNCTION('SEC_TO_TIME', a.slot.durationMinutes * 60)) > :startTime))
        AND a.status NOT IN ('CANCELLED')
    """)
    boolean hasActorConflict(@Param("actorId") UUID actorId,
                             @Param("date") LocalDate date,
                             @Param("startTime") LocalTime startTime,
                             @Param("endTime") LocalTime endTime);
}
