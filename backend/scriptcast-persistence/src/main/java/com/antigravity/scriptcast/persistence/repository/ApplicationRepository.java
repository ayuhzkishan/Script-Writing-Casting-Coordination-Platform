package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.Application;
import com.antigravity.scriptcast.domain.enums.ApplicationStatus;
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
public interface ApplicationRepository extends JpaRepository<Application, UUID> {
    boolean existsByActorIdAndRoleId(UUID actorId, UUID roleId);
    Optional<Application> findByActorIdAndRoleId(UUID actorId, UUID roleId);
    Page<Application> findByActorId(UUID actorId, Pageable pageable);
    Page<Application> findByRoleId(UUID roleId, Pageable pageable);
    List<Application> findByRoleIdAndStatus(UUID roleId, ApplicationStatus status);
    List<Application> findByRoleIdAndStatusNotIn(UUID roleId, List<ApplicationStatus> statuses);

    @Query("""
        SELECT a FROM Application a
        WHERE a.id IN :ids
    """)
    List<Application> findAllByIdIn(@Param("ids") List<UUID> ids);

    @Query("""
        SELECT a FROM Application a
        WHERE a.role.id = :roleId
        AND a.status NOT IN ('REJECTED', 'WITHDRAWN', 'NOT_SELECTED', 'SELECTED')
    """)
    List<Application> findOpenApplicationsByRole(@Param("roleId") UUID roleId);

    @Query("""
        SELECT a FROM Application a
        WHERE a.reopenFlag = true
        AND a.role.script.author.id = :authorId
    """)
    List<Application> findReopenFlagByRoleScriptAuthor(@Param("authorId") UUID authorId);
}
