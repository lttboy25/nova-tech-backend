package nhom11.nova.config;

import com.nimbusds.jose.JOSEException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import nhom11.nova.service.JwtBlacklistService;
import nhom11.nova.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;

@Component
@RequiredArgsConstructor
public class JwtDecoderConfig implements JwtDecoder {

    private final JwtService jwtService;
    private final JwtBlacklistService jwtBlacklistService;

    @Value("${SIGNER_KEY}")
    private String secretKey;

    private NimbusJwtDecoder jwtDecoder;

    @PostConstruct
    void init() {
        SecretKey key = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HS512");
        this.jwtDecoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }

    @Override
    public Jwt decode(String token) throws JwtException {
        try {
            // 1. Kiểm tra chữ ký + hạn
            if (!jwtService.verifyToken(token)) {
                throw new JwtException("Invalid token");
            }
            // 2. Kiểm tra token đã bị logout chưa (truyền token, KHÔNG phải jti)
            if (jwtBlacklistService.isRevoked(token)) {
                throw new JwtException("Token revoked");
            }
        } catch (ParseException | JOSEException ex) {
            throw new JwtException("Invalid token", ex);
        }
        Jwt jwt = jwtDecoder.decode(token);
        if (!"access".equals(jwt.getClaimAsString("typ"))) {
            throw new JwtException("Not an access token");
        }
        return jwt;
    }
}