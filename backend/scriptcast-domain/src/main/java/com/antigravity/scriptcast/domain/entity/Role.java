package com.antigravity.scriptcast.domain.entity;

import com.antigravity.scriptcast.domain.enums.RoleStatus;
import com.antigravity.scriptcast.domain.enums.RoleVisibility;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "roles")
@SQLRestriction("deleted_at IS NULL")
public class Role extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "script_id", nullable = false)
    private Script script;

    @Column(nullable = false)
    private String roleName;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String description;

    @Embedded
    private RoleRequirements requirements;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleVisibility visibility = RoleVisibility.INTERNAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoleStatus status = RoleStatus.UNDEFINED;

    @Column(name = "public_casting_url", unique = true)
    private String publicCastingUrl;

    public Role(Script script, String roleName) {
        this.script = script;
        this.roleName = roleName;
        this.status = RoleStatus.UNDEFINED;
        this.visibility = RoleVisibility.INTERNAL;
    }
}
