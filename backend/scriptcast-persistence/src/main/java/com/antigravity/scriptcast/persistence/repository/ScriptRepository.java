package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.Script;
import com.antigravity.scriptcast.domain.enums.ScriptStatus;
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
public interface ScriptRepository extends JpaRepository<Script, UUID> {
    Page<Script> findByAuthorId(UUID authorId, Pageable pageable);
    Page<Script> findByStatus(ScriptStatus status, Pageable pageable);

    @Query("""
        SELECT s FROM Script s
        WHERE s.author.id = :authorId
        AND s.status != 'ARCHIVED'
        ORDER BY s.updatedAt DESC
    """)
    List<Script> findActiveByAuthor(@Param("authorId") UUID authorId);

    @Query("""
        SELECT s FROM Script s
        JOIN s.collaborators c
        WHERE c.user.id = :userId
    """)
    Page<Script> findCollaboratedByUser(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
        SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
        FROM ScriptCollaborator c
        WHERE c.script.id = :scriptId AND c.user.id = :userId
    """)
    boolean isCollaborator(@Param("scriptId") UUID scriptId, @Param("userId") UUID userId);
}
