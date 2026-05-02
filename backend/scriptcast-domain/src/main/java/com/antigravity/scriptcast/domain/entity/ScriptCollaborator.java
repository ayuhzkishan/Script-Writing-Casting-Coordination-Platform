package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.CollaboratorPermission;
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
@Table(
    name = "script_collaborators",
    uniqueConstraints = @UniqueConstraint(columnNames = {"script_id", "user_id"})
)
public class ScriptCollaborator {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "script_id", nullable = false)
    private Script script;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CollaboratorPermission permission;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt;

    public ScriptCollaborator(Script script, User user, CollaboratorPermission permission) {
        this.script = script;
        this.user = user;
        this.permission = permission;
    }
}
