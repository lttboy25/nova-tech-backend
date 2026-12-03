package nhom11.nova.service;

import com.nimbusds.jose.JOSEException;
import nhom11.nova.entity.User;

import java.text.ParseException;
import java.util.Date;
import java.util.UUID;

public interface JwtService {
    String generateToken(User user);

    String refreshToken(User user);

    String extractJti(String token) throws ParseException;

    UUID extractUserId(String token) throws ParseException;

    boolean verifyToken(String token) throws ParseException, JOSEException;

    Date extractExpiration(String token) throws ParseException;

    String extractType(String token) throws ParseException;
}
