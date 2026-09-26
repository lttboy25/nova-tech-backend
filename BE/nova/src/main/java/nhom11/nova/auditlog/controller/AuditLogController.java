package nhom11.nova.auditlog.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auditlog.dto.AuditLogResponse;
import nhom11.nova.auditlog.service.AuditLogService;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.enums.AuditAction;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<Response<Page<AuditLogResponse>>> getLogs(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Response<Page<AuditLogResponse>> response = auditLogService.getLogs(userId, action, from, to, page, size);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @GetMapping("/{logId}")
    public ResponseEntity<Response<AuditLogResponse>> getLogById(@PathVariable UUID logId) {
        Response<AuditLogResponse> response = auditLogService.getLogById(logId);
        return ResponseEntity.status(response.getCode()).body(response);
    }

    @GetMapping("/ip/{ip}")
    public ResponseEntity<Response<Page<AuditLogResponse>>> getLogsByIp(
            @PathVariable String ip,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Response<Page<AuditLogResponse>> response = auditLogService.getLogsByIp(ip, page, size);
        return ResponseEntity.status(response.getCode()).body(response);
    }
}