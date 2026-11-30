package nhom11.nova.dto.user;

import jakarta.validation.constraints.Email;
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
public class UpdateProfileRequest {
    @Size(min = 2, max = 100, message = "FULLNAME_INVALID_LENGTH")
    @Pattern(
            regexp = PatternUtils.FULL_NAME_PATTERN,
            message = "FULLNAME_INVALID"
    )
    private String fullName;

    @Pattern(
            regexp = PatternUtils.PHONE_PATTERN,
            message = "PHONE_INVALID"
    )
    private String phone;

    // Địa chỉ mặc định của khách (FE gửi từ trang Hồ sơ và tự lưu sau lần đặt hàng đầu tiên)
    @Size(max = 255, message = "ADDRESS_TOO_LONG")
    private String address;

    private String avatar;

    private String publicId;
}
