package nhom11.nova.auditlog.dto;

import lombok.*;
import nhom11.nova.enums.AuditAction;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    private UUID logId;
    private UUID userId;
    private String userEmail;
    private AuditAction action;
    private String entityName;
    private String description;
    private String ipAddress;
    private LocalDateTime createdAt;
}