package com.antigravity.scriptcast.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class FeedbackRatings {

    @Min(1) @Max(10)
    @Column(name = "rating_performance")
    private int performance;

    @Min(1) @Max(10)
    @Column(name = "rating_physical_fit")
    private int physicalFit;

    @Min(1) @Max(10)
    @Column(name = "rating_range")
    private int range;

    @Min(1) @Max(10)
    @Column(name = "rating_direction_responsiveness")
    private int directionResponsiveness;

    @Min(1) @Max(10)
    @Column(name = "rating_overall_impression")
    private int overallImpression;
}
