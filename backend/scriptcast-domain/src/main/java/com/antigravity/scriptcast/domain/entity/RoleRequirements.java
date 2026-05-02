package com.antigravity.scriptcast.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class RoleRequirements {

    @Column(name = "age_min")
    private Integer ageMin;

    @Column(name = "age_max")
    private Integer ageMax;

    @Column(name = "gender_specification")
    private String genderSpecification;

    @ElementCollection
    @CollectionTable(name = "role_required_skills", joinColumns = @JoinColumn(name = "role_id"))
    @Column(name = "skill")
    private Set<String> requiredSkills = new HashSet<>();

    @Column(name = "scene_count")
    private Integer sceneCount;

    @Lob
    @Column(name = "character_notes", columnDefinition = "TEXT")
    private String characterNotes;
}
