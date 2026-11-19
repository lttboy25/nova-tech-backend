package nhom11.nova.dto.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import nhom11.nova.util.PatternUtils;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LogoutRequest {
    @NotBlank(message = "TOKEN_REQUIRED")
    @Pattern(regexp = PatternUtils.TOKEN_PATTERN, message = "TOKEN_REQUIRED")
    private String accessToken;

    @NotBlank(message = "TOKEN_REQUIRED")
    @Pattern(regexp = PatternUtils.TOKEN_PATTERN, message = "TOKEN_REQUIRED")
    private String refreshToken;
}
