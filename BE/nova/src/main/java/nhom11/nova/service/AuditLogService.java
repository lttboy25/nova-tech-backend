package nhom11.nova.service;

import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.dto.audit.AuditLogResponse;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.entity.User;
import nhom11.nova.enums.AuditAction;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.UUID;

public interface AuditLogService {
    Responsed<Page<AuditLogResponse>> getLogs(
            UUID userId, AuditAction action, LocalDateTime from, LocalDateTime to,
            int page, int size);

    Responsed<AuditLogResponse> getLogById(UUID logId);

    Responsed<Page<AuditLogResponse>> getLogsByIp(String ip, int page, int size);

    default AuditLogResponse toResponse(AuditLog log) {
        User user = log.getUser();

        return AuditLogResponse.builder()
                .logId(log.getLogId())
                .userId(user != null ? user.getId() : null)
                .userEmail(user != null ? user.getEmail() : null)
                .action(log.getAction())
                .entityName(log.getEntityName())
                .description(log.getDescription())
                .ipAddress(log.getIpAddress())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
