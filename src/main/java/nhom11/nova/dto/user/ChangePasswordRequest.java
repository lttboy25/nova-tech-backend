package nhom11.nova.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.util.PatternUtils;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data

public class ChangePasswordRequest {
    @NotBlank(message = "PASSWORD_REQUIRED")
    @Size(min = 8, max = 64, message = "PASSWORD_INVALID_LENGTH")
    @Pattern(
            regexp = PatternUtils.PASSWORD_PATTERN,
            message = "PASSWORD_WEAK"
    )
    private String oldPassword;

    @NotBlank(message = "PASSWORD_REQUIRED")
    @Size(min = 8, max = 64, message = "PASSWORD_INVALID_LENGTH")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S+$",
            message = "PASSWORD_WEAK"
    )
    private String newPassword;
}
