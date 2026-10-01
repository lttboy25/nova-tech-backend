package nhom11.nova.security.config;

import com.nimbusds.jose.JOSEException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.service.impl.JwtServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.text.ParseException;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtDecoderConfig implements JwtDecoder {

    private final JwtServiceImpl jwtServiceImpl;
    private NimbusJwtDecoder jwtDecoder;

    @Value("${SIGNER_KEY}")
    private String secretKey;

    @Override
    public Jwt decode(String token) throws JwtException {
        log.info("Decoding JWT Token");
        try {
            if (!jwtServiceImpl.verifyToken(token)) {
                throw new JwtException("Invalid token");
            }
            if (Objects.isNull(jwtDecoder)) {
                SecretKey secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HS512");
                jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec).macAlgorithm(MacAlgorithm.HS512).build();
            }
        } catch (ParseException | JOSEException ex) {
            throw new RuntimeException(ex);
        }
        return jwtDecoder.decode(token);
    }
}