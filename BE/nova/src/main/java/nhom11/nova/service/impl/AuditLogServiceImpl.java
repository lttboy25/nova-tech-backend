package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.audit.AuditLogResponse;
import nhom11.nova.repository.specification.AuditLogSpecification;
import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.repository.AuditLogRepository;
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
        public Responsed<Page<AuditLogResponse>> getLogs(
                UUID userId, AuditAction action, LocalDateTime from, LocalDateTime to,
                int page, int size) {
                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

                Page<AuditLogResponse> result = auditLogRepository
                                .findAll(AuditLogSpecification.filterBy(userId, action, from, to), pageable)
                                .map(this::toResponse);

                return Responsed.<Page<AuditLogResponse>>builder()
                                .code(200)
                                .message("Lấy danh sách log thành công")
                                .result(result)
                                .build();
        }

        @Override
        public Responsed<AuditLogResponse> getLogById(UUID logId) {
                AuditLog log = auditLogRepository.findById(logId).orElse(null);

                if (log == null) {
                        return Responsed.<AuditLogResponse>builder()
                                        .code(404)
                                        .message("Log not found")
                                        .result(null)
                                        .build();
                }

                return Responsed.<AuditLogResponse>builder()
                                .code(200)
                                .message("")
                                .result(toResponse(log))
                                .build();
        }

        @Override
        public Responsed<Page<AuditLogResponse>> getLogsByIp(String ip, int page, int size) {
                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

                Page<AuditLogResponse> result = auditLogRepository.findByIpAddress(ip, pageable)
                                .map(this::toResponse);

                return Responsed.<Page<AuditLogResponse>>builder()
                                .code(200)
                                .message("Lấy log theo IP thành công")
                                .result(result)
                                .build();
        }

}