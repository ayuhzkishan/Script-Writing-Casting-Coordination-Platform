package com.antigravity.scriptcast.service.shared;

import com.antigravity.scriptcast.domain.entity.AuditLog;
import com.antigravity.scriptcast.domain.enums.AuditAction;
import com.antigravity.scriptcast.persistence.repository.AuditLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public void log(UUID actorId, String entityType, UUID entityId,
                    AuditAction action, Object before, Object after) {
        try {
            AuditLog entry = AuditLog.builder()
                    .actorId(actorId)
                    .entityType(entityType)
                    .entityId(entityId.toString())
                    .action(action)
                    .before(before != null ? objectMapper.writeValueAsString(before) : null)
                    .after(after != null ? objectMapper.writeValueAsString(after) : null)
                    .build();
            auditLogRepository.save(entry);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize audit log entry for entity {} {}", entityType, entityId, e);
        }
    }

    public void logAuth(UUID actorId, AuditAction action, String detail) {
        AuditLog entry = AuditLog.builder()
                .actorId(actorId)
                .entityType("AUTH")
                .entityId(actorId.toString())
                .action(action)
                .after(detail)
                .build();
        auditLogRepository.save(entry);
    }
}
