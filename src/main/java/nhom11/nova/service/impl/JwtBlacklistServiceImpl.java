package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.service.JwtService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class JwtBlacklistServiceImpl implements nhom11.nova.service.JwtBlacklistService {

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;

    @Override
    public void revoke(String token) throws ParseException {
        String jti = jwtService.extractJti(token);
        Date exp = jwtService.extractExpiration(token);

        Duration ttl = Duration.between(Instant.now(), exp.toInstant());
        if (ttl.isNegative() || ttl.isZero()) return;

        redisTemplate.opsForValue().set(PREFIX + jti, "revoked", ttl);
    }

    @Override
    public boolean isRevoked(String token) throws ParseException {
        return Boolean.TRUE.equals(
                redisTemplate.hasKey(PREFIX + jwtService.extractJti(token)));
    }

}
