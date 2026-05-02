package com.antigravity.scriptcast.feedback;

import com.antigravity.scriptcast.domain.entity.Feedback;
import com.antigravity.scriptcast.domain.entity.FeedbackRatings;
import com.antigravity.scriptcast.domain.enums.FeedbackStatus;

import java.time.Instant;
import java.util.UUID;

public record FeedbackResponse(
        UUID id,
        UUID auditionId,
        UUID actorId,
        RatingsResponse ratings,
        String comments,
        String directorRationale,
        FeedbackStatus status,
        boolean visibleToActor,
        Instant createdAt,
        Instant updatedAt
) {
    public static FeedbackResponse from(Feedback f) {
        RatingsResponse ratings = null;
        if (f.getRatings() != null) {
            FeedbackRatings r = f.getRatings();
            ratings = new RatingsResponse(r.getPerformance(), r.getPhysicalFit(), r.getRange(),
                    r.getDirectionResponsiveness(), r.getOverallImpression());
        }
        return new FeedbackResponse(
                f.getId(),
                f.getAudition().getId(),
                f.getAudition().getApplication().getActor().getId(),
                ratings,
                f.getComments(),
                f.getDirectorRationale(),
                f.getStatus(),
                f.isVisibleToActor(),
                f.getCreatedAt(),
                f.getUpdatedAt()
        );
    }

    public record RatingsResponse(
            int performance, int physicalFit, int range,
            int directionResponsiveness, int overallImpression
    ) {}
}
