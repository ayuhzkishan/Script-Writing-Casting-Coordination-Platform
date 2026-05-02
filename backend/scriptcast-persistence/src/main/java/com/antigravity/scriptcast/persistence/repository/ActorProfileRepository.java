package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.ActorProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ActorProfileRepository extends JpaRepository<ActorProfile, UUID> {
    Optional<ActorProfile> findByUserId(UUID userId);
    boolean existsByUserId(UUID userId);

    @Query("""
        SELECT ap FROM ActorProfile ap
        WHERE (:location IS NULL OR ap.location LIKE %:location%)
        AND (:minAge IS NULL OR FUNCTION('TIMESTAMPDIFF', YEAR, ap.dateOfBirth, CURRENT_DATE) >= :minAge)
        AND (:maxAge IS NULL OR FUNCTION('TIMESTAMPDIFF', YEAR, ap.dateOfBirth, CURRENT_DATE) <= :maxAge)
        ORDER BY ap.completenessScore DESC
    """)
    Page<ActorProfile> searchActors(@Param("location") String location,
                                    @Param("minAge") Integer minAge,
                                    @Param("maxAge") Integer maxAge,
                                    Pageable pageable);

    @Query("""
        SELECT DISTINCT ap FROM ActorProfile ap
        JOIN ap.skills s
        WHERE LOWER(s) LIKE %:skill%
        ORDER BY ap.completenessScore DESC
    """)
    List<ActorProfile> findBySkill(@Param("skill") String skill);
}
