package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.UserRole;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "registration_otp")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationOtp {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    private String phone;
    private String fullName;
    private String address;
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private String otpHash;
    private int attempts;
    private LocalDateTime createdAt;
    private LocalDateTime expiryTime;
}
