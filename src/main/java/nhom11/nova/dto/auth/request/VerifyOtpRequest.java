package nhom11.nova.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VerifyOtpRequest {

    @NotBlank(message = "EMAIL_REQUIRED")
    @Email(message = "EMAIL_INVALID")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@gmail\\.com$", message = "EMAIL_MUST_BE_GMAIL")
    @Size(max = 255, message = "EMAIL_TOO_LONG")
    private String email;

    @Size(max = 6, min = 6,message = "EMAIL_TOO_LONG")
    @NotBlank(message = "OTP_BLANK")
    private String otp;
}
