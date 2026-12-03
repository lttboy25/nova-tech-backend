package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.RefreshToken;
import nhom11.nova.entity.User;
import nhom11.nova.repository.RefreshTokenRepository;
import nhom11.nova.service.JwtService;
import nhom11.nova.service.RefreshTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Override
    public void saveRefreshToken(User user, String token) throws ParseException {
        String jti = jwtService.extractJti(token);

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
        String jti = jwtService.extractJti(token);
        UUID userId = jwtService.extractUserId(token);

        return refreshTokenRepository.findByTokenId(jti)
                .map(rt -> !rt.isRevoked()
                        && rt.getUserId().equals(userId)          // token phải thuộc đúng user
                        && rt.getExpiryTime().isAfter(LocalDateTime.now()))
                .orElse(false);
    }

    @Override
    @Transactional
    public void revokeToken(String token) throws ParseException {
        refreshTokenRepository.findByTokenId(jwtService.extractJti(token))
                .ifPresent(rt -> { rt.setRevoked(true); refreshTokenRepository.save(rt); });
    }

    @Override
    @Transactional
    public void revokeAllByUser(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }


}