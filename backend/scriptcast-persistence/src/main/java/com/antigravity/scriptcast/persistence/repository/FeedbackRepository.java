package com.antigravity.scriptcast.persistence.repository;

import com.antigravity.scriptcast.domain.entity.Feedback;
import com.antigravity.scriptcast.domain.enums.FeedbackStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {
    Optional<Feedback> findByAuditionId(UUID auditionId);

    Optional<Feedback> findByAuditionIdAndVisibleToActorTrueAndStatus(UUID auditionId, FeedbackStatus status);
}
