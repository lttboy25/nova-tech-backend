package nhom11.nova.auditlog.service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auditlog.dto.AuditLogResponse;
import nhom11.nova.auditlog.specification.AuditLogSpecification;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.entity.User;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditLogService {

        private final AuditLogRepository auditLogRepository;

        public Response<Page<AuditLogResponse>> getLogs(
                        UUID userId, AuditAction action, LocalDateTime from, LocalDateTime to,
                        int page, int size) {
                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

                Page<AuditLogResponse> result = auditLogRepository
                                .findAll(AuditLogSpecification.filterBy(userId, action, from, to), pageable)
                                .map(this::toResponse);

                return Response.<Page<AuditLogResponse>>builder()
                                .code(200)
                                .message("Lấy danh sách log thành công")
                                .result(result)
                                .build();
        }

        public Response<AuditLogResponse> getLogById(UUID logId) {
                AuditLog log = auditLogRepository.findById(logId).orElse(null);

                if (log == null) {
                        return Response.<AuditLogResponse>builder()
                                        .code(404)
                                        .message("Log not found")
                                        .result(null)
                                        .build();
                }

                return Response.<AuditLogResponse>builder()
                                .code(200)
                                .message("")
                                .result(toResponse(log))
                                .build();
        }

        public Response<Page<AuditLogResponse>> getLogsByIp(String ip, int page, int size) {
                Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

                Page<AuditLogResponse> result = auditLogRepository.findByIpAddress(ip, pageable)
                                .map(this::toResponse);

                return Response.<Page<AuditLogResponse>>builder()
                                .code(200)
                                .message("Lấy log theo IP thành công")
                                .result(result)
                                .build();
        }

        private AuditLogResponse toResponse(AuditLog log) {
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