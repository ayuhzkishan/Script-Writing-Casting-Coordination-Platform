package com.antigravity.scriptcast.service.script.dto;

import java.util.Set;

public record ScriptUpdateRequest(
        String title,
        String content,
        Set<String> tags,
        String commitMessage
) {}
