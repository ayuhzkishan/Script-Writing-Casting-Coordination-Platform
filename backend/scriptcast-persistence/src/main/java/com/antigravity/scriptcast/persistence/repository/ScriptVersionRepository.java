package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.ScriptVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ScriptVersionRepository extends JpaRepository<ScriptVersion, UUID> {
    List<ScriptVersion> findByScriptIdOrderByVersionNumberDesc(UUID scriptId);
    Optional<ScriptVersion> findByScriptIdAndVersionNumber(UUID scriptId, Integer versionNumber);
    Optional<ScriptVersion> findTopByScriptIdOrderByVersionNumberDesc(UUID scriptId);
}
