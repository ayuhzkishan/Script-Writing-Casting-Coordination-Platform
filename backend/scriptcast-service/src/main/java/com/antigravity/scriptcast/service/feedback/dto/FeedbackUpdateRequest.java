package com.antigravity.scriptcast.service.feedback.dto;

public record FeedbackUpdateRequest(
        Integer performance,
        Integer physicalFit,
        Integer range,
        Integer directionResponsiveness,
        Integer overallImpression,
        String comments,
        String directorRationale
) {}
