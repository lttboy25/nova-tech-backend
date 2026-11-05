package nhom11.nova.service.impl;


import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.RefreshToken;
import nhom11.nova.entity.User;
import nhom11.nova.repository.RefreshTokenRepository;
import nhom11.nova.service.RefreshTokenService;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtServiceImpl jwtServiceImpl;

    @Override
    public void saveRefreshToken(User user, String token) throws ParseException {
        String jti = jwtServiceImpl.extractJti(token);

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenId(jti)
                .userId(user.getId())
                .expiryTime(LocalDateTime.now().plusDays(30))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
    }

    @Override
    public boolean isTokenValid(String token) throws ParseException {
        String jti = jwtServiceImpl.extractJti(token);

        return refreshTokenRepository.findByTokenId(jti)
                .map(rt -> !rt.isRevoked() && rt.getExpiryTime().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    @Override
    public void revokeToken(String token) throws ParseException {
        String jti = jwtServiceImpl.extractJti(token);

        RefreshToken refreshToken = refreshTokenRepository.findByTokenId(jti)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }
}