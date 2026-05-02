package com.antigravity.scriptcast.script;

import com.antigravity.scriptcast.domain.entity.Script;
import com.antigravity.scriptcast.domain.enums.ScriptStatus;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ScriptResponse(
        UUID id,
        String title,
        String content,
        UUID authorId,
        String authorName,
        ScriptStatus status,
        Set<String> tags,
        Integer currentVersionNumber,
        Instant createdAt,
        Instant updatedAt
) {
    public static ScriptResponse from(Script s) {
        return new ScriptResponse(
                s.getId(), s.getTitle(), s.getContent(),
                s.getAuthor().getId(), s.getAuthor().getName(),
                s.getStatus(), s.getTags(), s.getCurrentVersionNumber(),
                s.getCreatedAt(), s.getUpdatedAt()
        );
    }
}
