package nhom11.nova.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.UserRole;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UserProfileResponse {

    private String email;
    private String username;
    private String phone;
    private String fullName;
    private String address;
    private UserRole role;
    private LocalDateTime createAt;
}
