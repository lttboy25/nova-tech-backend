package nhom11.nova.dto.auth.request;

import lombok.Data;

@Data
public class RefreshTokenRequest {
    private String refreshToken;
}