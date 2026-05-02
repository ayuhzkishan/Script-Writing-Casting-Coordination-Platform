package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.Role;
import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.RoleVisibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    Page<Role> findByStatus(RoleStatus status, Pageable pageable);
    Page<Role> findByScriptId(UUID scriptId, Pageable pageable);
    List<Role> findByScriptIdAndStatus(UUID scriptId, RoleStatus status);

    @Query("""
        SELECT r FROM Role r
        WHERE r.status = 'OPEN_FOR_APPLICATIONS'
        AND r.visibility = 'PUBLIC'
        ORDER BY r.updatedAt DESC
    """)
    Page<Role> findPublicOpenRoles(Pageable pageable);

    @Query("""
        SELECT r FROM Role r
        WHERE r.status IN ('OPEN_FOR_APPLICATIONS', 'DEFINED')
        AND r.script.id = :scriptId
    """)
    List<Role> findActiveRolesByScript(@Param("scriptId") UUID scriptId);

    @Query("""
        SELECT r FROM Role r
        WHERE r.status = 'OPEN_FOR_APPLICATIONS'
        AND (:status IS NULL OR r.status = :status)
        AND (:visibility IS NULL OR r.visibility = :visibility)
    """)
    Page<Role> findByFilters(@Param("status") RoleStatus status,
                             @Param("visibility") RoleVisibility visibility,
                             Pageable pageable);

    @Query("""
        SELECT r FROM Role r
        WHERE r.status = 'OPEN_FOR_APPLICATIONS'
        AND r.visibility = 'PUBLIC'
        AND (LOWER(r.roleName) LIKE %:query%
             OR LOWER(r.description) LIKE %:query%)
        ORDER BY r.updatedAt DESC
    """)
    Page<Role> searchByName(@Param("query") String query, Pageable pageable);
}
