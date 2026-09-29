package nhom11.nova.thieu.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

/**
 * Tiện ích lấy thông tin người dùng hiện tại từ SecurityContext (JWT).
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

//    public static UUID getCurrentUserId() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
//            throw new RuntimeException("Không xác định được người dùng hiện tại");
//        }
//
//        String userId = jwt.getClaimAsString("userId");
//        if (userId == null) {
//            throw new RuntimeException("Token không hợp lệ: thiếu userId");
//        }
//
//        return UUID.fromString(userId);
//    }

    public static UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new RuntimeException("Không xác định được người dùng hiện tại");
        }

        // Ưu tiên đọc 'userId', nếu null sẽ rơi về đọc 'sub' (Subject)
        String userIdStr = jwt.getClaimAsString("userId");
        if (userIdStr == null || userIdStr.isBlank()) {
            userIdStr = jwt.getSubject();
        }

        if (userIdStr == null || userIdStr.isBlank()) {
            throw new RuntimeException("Token không hợp lệ: thiếu userId hoặc sub claim");
        }

        try {
            return UUID.fromString(userIdStr);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Định dạng UUID không hợp lệ từ Token: " + userIdStr, e);
        }
    }

    public static boolean isManager() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_MANAGER"));
    }
}
