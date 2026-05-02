package com.antigravity.scriptcast.service.script.dto;

import java.util.Set;

public record ScriptCreateRequest(
        String title,
        String content,
        Set<String> tags
) {}
