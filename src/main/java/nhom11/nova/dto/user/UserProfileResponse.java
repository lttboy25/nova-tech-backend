package nhom11.nova.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.UserRole;
import nhom11.nova.enums.UserStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UserProfileResponse {
    private UUID id;
    private String email;
    private String username;
    private String phone;
    private String fullName;
    private String address;
    private UserRole role;
    private UserStatus status;
    private LocalDateTime createAt;
}
