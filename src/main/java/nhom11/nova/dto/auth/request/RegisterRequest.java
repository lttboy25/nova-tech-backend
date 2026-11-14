package nhom11.nova.dto.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class RegisterRequest {
    @NotBlank(message = "FULLNAME_REQUIRED")
    @Size(min = 2, max = 100, message = "FULLNAME_INVALID_LENGTH")
    @Pattern(
            regexp = "^[\\p{L}]+(?:[\\p{L} .'-]*[\\p{L}])?$",
            message = "FULLNAME_INVALID"
    )
    private String fullname;


    @NotBlank(message = "EMAIL_REQUIRED")
    @Email(message = "EMAIL_INVALID")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@gmail\\.com$", message = "EMAIL_MUST_BE_GMAIL")
    @Size(max = 255, message = "EMAIL_TOO_LONG")
    private String email;


    @NotBlank(message = "PHONE_REQUIRED")
    @Pattern(
            regexp = "^0[0-9]{9}$",
            message = "PHONE_INVALID"
    )
    private String phone;


    @Size(max = 255, message = "ADDRESS_TOO_LONG")
    private String address;


    @NotBlank(message = "PASSWORD_REQUIRED")
    @Size(min = 8, max = 64, message = "PASSWORD_INVALID_LENGTH")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S+$",
            message = "PASSWORD_WEAK"
    )
    private String password;
}