package com.antigravity.scriptcast.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "actor_profiles")
@SQLRestriction("deleted_at IS NULL")
public class ActorProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "headshot_url")
    private String headshotUrl;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String bio;

    @ElementCollection
    @CollectionTable(name = "actor_skills", joinColumns = @JoinColumn(name = "actor_profile_id"))
    @Column(name = "skill_taxonomy_id")
    private Set<String> skills = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "actor_portfolio_urls", joinColumns = @JoinColumn(name = "actor_profile_id"))
    @Column(name = "url")
    private List<String> portfolioUrls = new ArrayList<>();

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    private String location;

    @Column(name = "height_cm")
    private Integer heightCm;

    @Column(name = "gender")
    private String gender;

    @Column(name = "completeness_score")
    private int completenessScore = 0;

    @Column(name = "complete_badge")
    private boolean completeBadge = false;

    @OneToMany(mappedBy = "actorProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ActorAvailability> availabilityBlocks = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "actor_experience", joinColumns = @JoinColumn(name = "actor_profile_id"))
    private List<ExperienceEntry> experienceEntries = new ArrayList<>();

    public boolean hasAvailabilityFilledFor30Days() {
        if (availabilityBlocks.isEmpty()) return false;
        LocalDate now = LocalDate.now();
        LocalDate thirtyDaysLater = now.plusDays(30);
        return availabilityBlocks.stream()
            .anyMatch(block -> !block.getStartDate().isAfter(now)
                && !block.getEndDate().isBefore(thirtyDaysLater));
    }
}
