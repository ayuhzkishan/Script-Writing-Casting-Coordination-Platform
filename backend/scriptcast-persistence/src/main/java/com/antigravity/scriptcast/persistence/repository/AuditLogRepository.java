package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.AuditLog;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    Page<AuditLog> findByActorId(UUID actorId, Pageable pageable);
    Page<AuditLog> findByEntityType(String entityType, Pageable pageable);
    Page<AuditLog> findByEntityId(String entityId, Pageable pageable);

    @Query("""
        SELECT a FROM AuditLog a
        WHERE (:actorId IS NULL OR a.actorId = :actorId)
        AND (:entityType IS NULL OR a.entityType = :entityType)
        AND (:action IS NULL OR a.action = :action)
        AND (:from IS NULL OR a.timestamp >= :from)
        AND (:to IS NULL OR a.timestamp <= :to)
        ORDER BY a.timestamp DESC
    """)
    Page<AuditLog> findByFilters(@Param("actorId") UUID actorId,
                                 @Param("entityType") String entityType,
                                 @Param("action") AuditAction action,
                                 @Param("from") Instant from,
                                 @Param("to") Instant to,
                                 Pageable pageable);

    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);
}
