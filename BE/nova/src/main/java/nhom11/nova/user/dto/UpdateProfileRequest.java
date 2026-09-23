package nhom11.nova.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdateProfileRequest {
    private String fullName;
    private String username;
    private String address;
    private String phone;
}
