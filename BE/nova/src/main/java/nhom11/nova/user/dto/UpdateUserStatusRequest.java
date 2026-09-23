package nhom11.nova.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.UserStatus;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UpdateUserStatusRequest {
    private UUID id;
    private UserStatus status;
}
