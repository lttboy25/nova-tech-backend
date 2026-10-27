package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.audit.AuditLogResponse;
import nhom11.nova.service.impl.AuditLogServiceImpl;
import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogServiceImpl auditLogService;

    @GetMapping
    public ResponseEntity<Responsed<Page<AuditLogResponse>>> getLogs(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Responsed<Page<AuditLogResponse>> responsed = auditLogService.getLogs(userId, action, from, to, page, size);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @GetMapping("/{logId}")
    public ResponseEntity<Responsed<AuditLogResponse>> getLogById(@PathVariable UUID logId) {
        Responsed<AuditLogResponse> responsed = auditLogService.getLogById(logId);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }

    @GetMapping("/ip/{ip}")
    public ResponseEntity<Responsed<Page<AuditLogResponse>>> getLogsByIp(
            @PathVariable String ip,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Responsed<Page<AuditLogResponse>> responsed = auditLogService.getLogsByIp(ip, page, size);
        return ResponseEntity.status(responsed.getCode()).body(responsed);
    }
}