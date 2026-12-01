package nhom11.nova.repository;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import nhom11.nova.entity.AuditLog;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID>,
        JpaSpecificationExecutor<AuditLog> {

    Page<AuditLog> findByIpAddress(String ipAddress, Pageable pageable);

    // Xóa tài khoản: giữ lại nhật ký nhưng bỏ liên kết tới người dùng (user_id = NULL)
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("UPDATE AuditLog a SET a.user = null WHERE a.user.id = :userId")
    int detachUser(@org.springframework.data.repository.query.Param("userId") UUID userId);
}
