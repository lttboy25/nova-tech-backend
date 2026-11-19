package nhom11.nova.dto.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import nhom11.nova.util.PatternUtils;

@Data
public class RefreshTokenRequest {

    @NotBlank
    @Pattern(regexp = PatternUtils.TOKEN_PATTERN, message = "TOKEN_REQUIRED")
    private String refreshToken;
}