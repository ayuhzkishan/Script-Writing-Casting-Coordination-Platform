package com.antigravity.scriptcast.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class ExperienceEntry {

    @Column(name = "exp_title")
    private String title;

    @Column(name = "exp_production")
    private String production;

    @Column(name = "exp_role")
    private String role;

    @Column(name = "exp_director")
    private String director;

    @Column(name = "exp_start_year")
    private Integer startYear;

    @Column(name = "exp_end_year")
    private Integer endYear;

    @Column(name = "exp_description", columnDefinition = "TEXT")
    private String description;
}
