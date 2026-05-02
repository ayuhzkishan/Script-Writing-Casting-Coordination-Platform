package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.Audition;
import com.antigravity.scriptcast.domain.enums.AuditionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuditionRepository extends JpaRepository<Audition, UUID> {
    Optional<Audition> findByApplicationId(UUID applicationId);
    List<Audition> findBySlotId(UUID slotId);
    Page<Audition> findByApplicationActorId(UUID actorId, Pageable pageable);

    @Query("""
        SELECT a FROM Audition a
        WHERE a.application.actor.id = :actorId
        AND a.slot.date >= CURRENT_DATE
        AND a.status IN ('SCHEDULED', 'IN_PROGRESS')
        ORDER BY a.slot.date ASC, a.slot.time ASC
    """)
    List<Audition> findUpcomingForActor(@Param("actorId") UUID actorId);

    @Query("""
        SELECT a FROM Audition a
        WHERE a.slot.id = :slotId
        AND a.status NOT IN ('CANCELLED')
    """)
    List<Audition> findActiveBySlot(@Param("slotId") UUID slotId);
}
