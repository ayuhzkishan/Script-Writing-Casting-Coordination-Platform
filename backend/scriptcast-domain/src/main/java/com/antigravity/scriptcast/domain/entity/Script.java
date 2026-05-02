package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.ScriptStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "scripts")
@SQLRestriction("deleted_at IS NULL")
public class Script extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScriptStatus status = ScriptStatus.DRAFT;

    @ElementCollection
    @CollectionTable(name = "script_tags", joinColumns = @JoinColumn(name = "script_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @OneToMany(mappedBy = "script", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("versionNumber ASC")
    private List<ScriptVersion> versions = new ArrayList<>();

    @Column(name = "current_version_number")
    private Integer currentVersionNumber = 0;

    @OneToMany(mappedBy = "script", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScriptCollaborator> collaborators = new ArrayList<>();

    @OneToMany(mappedBy = "script", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Role> roles = new ArrayList<>();

    public Script(String title, String content, User author) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.status = ScriptStatus.DRAFT;
    }
}
