package nhom11.nova.service;

import nhom11.nova.entity.User;

import java.text.ParseException;
import java.util.UUID;

public interface RefreshTokenService {
    void saveRefreshToken(User user, String token) throws ParseException;

    boolean isTokenValid(String token) throws ParseException;

    void revokeToken(String token) throws ParseException;

    void revokeAllByUser(UUID userId);
}
