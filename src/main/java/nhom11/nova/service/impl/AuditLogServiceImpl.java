package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.audit.AuditLogResponse;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.AuditLogRepository;
import nhom11.nova.repository.specification.AuditLogSpecification;
import nhom11.nova.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    public Page<AuditLogResponse> getLogs(
            UUID userId, AuditAction action, LocalDateTime from, LocalDateTime to,
            int page, int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return auditLogRepository
                .findAll(AuditLogSpecification.filterBy(userId, action, from, to), pageable)
                .map(this::toResponse);
    }

    @Override
    public AuditLogResponse getLogById(UUID logId) {
        AuditLog log = auditLogRepository.findById(logId)
                .orElseThrow(() -> new AppException(ErrorCode.AUDIT_LOG_NOT_FOUND));
        return toResponse(log);
    }

    @Override
    public Page<AuditLogResponse> getLogsByIp(String ip, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return auditLogRepository.findByIpAddress(ip, pageable).map(this::toResponse);
    }

}
