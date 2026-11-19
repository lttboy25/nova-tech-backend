package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.audit.AuditLogResponse;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.service.impl.AuditLogServiceImpl;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class AuditLogController {

    private final AuditLogServiceImpl auditLogService;

    @GetMapping
    public Response<Page<AuditLogResponse>> getLogs(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.success("Lấy danh sách log thành công",
                auditLogService.getLogs(userId, action, from, to, page, size));
    }

    @GetMapping("/{logId}")
    public Response<AuditLogResponse> getLogById(@PathVariable UUID logId) {
        return Response.success("Lấy chi tiết log thành công", auditLogService.getLogById(logId));
    }

    @GetMapping("/ip/{ip}")
    public Response<Page<AuditLogResponse>> getLogsByIp(
            @PathVariable String ip,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.success("Lấy log theo IP thành công", auditLogService.getLogsByIp(ip, page, size));
    }
}
