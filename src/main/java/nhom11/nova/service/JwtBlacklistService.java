package nhom11.nova.service;

import java.text.ParseException;

public interface JwtBlacklistService {
    String PREFIX = "jwt:blacklist:";

    void revoke(String token) throws ParseException;

    boolean isRevoked(String token) throws ParseException;
}
