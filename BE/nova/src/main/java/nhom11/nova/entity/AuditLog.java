package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID logId;

    private String action;

    private String description;

    private LocalDateTime timestamp;

    private String ipAddress;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
