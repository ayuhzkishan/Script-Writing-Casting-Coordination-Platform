package com.antigravity.scriptcast.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "script_versions")
public class ScriptVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "script_id", nullable = false)
    private Script script;

    @Column(nullable = false)
    private Integer versionNumber;

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    private String contentSnapshot;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String contentDelta;

    @Column(name = "commit_message")
    private String commitMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt;

    public ScriptVersion(Script script, Integer versionNumber, String contentSnapshot,
                         String contentDelta, String commitMessage, User createdBy) {
        this.script = script;
        this.versionNumber = versionNumber;
        this.contentSnapshot = contentSnapshot;
        this.contentDelta = contentDelta;
        this.commitMessage = commitMessage;
        this.createdBy = createdBy;
    }
}
