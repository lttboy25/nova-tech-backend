package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.request.LoginRequest;
import nhom11.nova.dto.auth.request.RefreshTokenRequest;
import nhom11.nova.dto.auth.request.UserCreateRequest;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.auth.response.UserRespones;
import nhom11.nova.entity.AuditLog;
import nhom11.nova.entity.Cart;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.enums.UserRole;
import nhom11.nova.entity.User;
import nhom11.nova.enums.UserStatus;
import nhom11.nova.repository.AuditLogRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.AuthenticationService;
import nhom11.nova.util.RequestUtils;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

        private final AuthenticationManager authenticationManager;
        private final JwtServiceImpl jwtServiceImpl;
        private final RefreshTokenServiceImpl refreshTokenServiceImpl;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuditLogRepository auditLogRepository;

        @Override
        public UserRespones register(UserCreateRequest userCreateRequest) {
                if (userRepository.findByEmail(userCreateRequest.getEmail()).isPresent()) {
                        throw new RuntimeException("Email already exists");
                }

                String encodedPassword = passwordEncoder.encode(userCreateRequest.getPassword());

                User user = User.builder()
                                .email(userCreateRequest.getEmail())
                                .password(encodedPassword)
                                .role(UserRole.CUSTOMER)
                                .createdAt(LocalDateTime.now())
                                .status(UserStatus.ACTIVE)
                                .build();

                Cart newCart = Cart.builder()
                                .user(user)
                                .build();
                user.setCart(newCart);

                userRepository.save(user);

                return UserRespones.builder()
                                .email(user.getEmail())
                                .password(encodedPassword)
                                .build();
        }

        @Override
        public LoginResponse login(LoginRequest loginRequest) throws ParseException {
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                                loginRequest.getEmail(), loginRequest.getPassword());
                Authentication authentication = authenticationManager.authenticate(authenticationToken);

                User user = (User) authentication.getPrincipal();

                String accessToken = jwtServiceImpl.generateToken(user);
                String refreshToken = jwtServiceImpl.refreshToken(user);

                refreshTokenServiceImpl.saveRefreshToken(user, refreshToken);

                user.setLastLogin(LocalDateTime.now());
                userRepository.save(user);

                auditLogRepository.save(AuditLog.builder()
                                .user(user)
                                .action(AuditAction.LOGIN)
                                .entityName("User")
                                .description("User logged in")
                                .ipAddress(RequestUtils.getClientIp())
                                .build());

                return LoginResponse.builder()
                                .accessToken(accessToken)
                                .refreshToken(refreshToken)
                                .build();
        }

        @Override
        public LoginResponse refresh(RefreshTokenRequest request) throws ParseException {
                String refreshToken = request.getRefreshToken();

                if (!refreshTokenServiceImpl.isTokenValid(refreshToken)) {
                        throw new RuntimeException("Refresh token is invalid or expired");
                }

                UUID userId = jwtServiceImpl.extractUserId(refreshToken);
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                String newAccessToken = jwtServiceImpl.generateToken(user);

                return LoginResponse.builder()
                                .accessToken(newAccessToken)
                                .refreshToken(refreshToken)
                                .build();
        }

        @Override
        public void logout(RefreshTokenRequest request) throws ParseException {
                refreshTokenServiceImpl.revokeToken(request.getRefreshToken());
        }
}