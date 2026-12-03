package nhom11.nova.service.impl;

import com.nimbusds.jose.JOSEException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.request.*;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.entity.*;
import nhom11.nova.enums.AuditAction;
import nhom11.nova.enums.UserRole;
import nhom11.nova.enums.UserStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.AuditLogRepository;
import nhom11.nova.repository.PasswordResetOtpRepository;
import nhom11.nova.repository.RegistrationOtpRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.AuthenticationService;
import nhom11.nova.service.EmailService;
import nhom11.nova.service.JwtBlacklistService;
import nhom11.nova.service.JwtService;
import nhom11.nova.service.RefreshTokenService;
import nhom11.nova.util.RequestUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

        private final AuthenticationManager authenticationManager;
        private final JwtService jwtService;
        private final RefreshTokenService refreshTokenService;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuditLogRepository auditLogRepository;
        private final EmailService emailService;
        private final PasswordResetOtpRepository otpRepository;
        private final JwtBlacklistService jwtBlacklistService;

        private static final SecureRandom RANDOM = new SecureRandom();
        private static final int OTP_TTL_MINUTES = 5;
        private static final int MAX_ATTEMPTS = 5;
        private static final int RESEND_COOLDOWN_SECONDS = 60;
        private final RegistrationOtpRepository registrationOtpRepository;

@Override
        public void registerCustomer(RegisterRequest request) {
                requestRegister(request, UserRole.CUSTOMER);
        }

        @Override
        public void registerManager(RegisterRequest request) {
                requestRegister(request, UserRole.MANAGER);
        }

        private void requestRegister(RegisterRequest req, UserRole role) {
                if (userRepository.existsUserByEmail(req.getEmail())
                        || userRepository.existsUserByPhone(req.getPhone())) {
                        throw new AppException(ErrorCode.USER_EXISTED);
                }

                RegistrationOtp pending = registrationOtpRepository.findByEmail(req.getEmail()).orElse(null);

                if (pending != null && pending.getCreatedAt()
                        .plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(LocalDateTime.now())) {
                        throw new AppException(ErrorCode.OTP_TOO_SOON); // thêm vào ErrorCode
                }
                if (pending == null) pending = new RegistrationOtp();

                String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
                LocalDateTime now = LocalDateTime.now();

                // Ghi đè bản ghi cũ (nếu có) thay vì delete + insert, tránh vướng unique(email)
                pending.setEmail(req.getEmail());
                pending.setPhone(req.getPhone());
                pending.setFullName(req.getFullName());
                pending.setAddress(req.getAddress() == null ? "" : req.getAddress());
                pending.setPasswordHash(passwordEncoder.encode(req.getPassword()));
                pending.setRole(role);
                pending.setOtpHash(passwordEncoder.encode(otp));
                pending.setAttempts(0);
                pending.setCreatedAt(now);
                pending.setExpiryTime(now.plusMinutes(OTP_TTL_MINUTES));
                registrationOtpRepository.save(pending);

                emailService.send(req.getEmail(), "Mã OTP xác nhận đăng ký Nova Tech",
                        "Mã OTP của bạn là: " + otp + "\nMã có hiệu lực " + OTP_TTL_MINUTES
                                + " phút. Không chia sẻ mã này cho bất kỳ ai.");
        }

        @Override
        @Transactional(dontRollbackOn = AppException.class) // giữ lại attempts++ / xóa OTP hết hạn
        public UserProfileResponse verifyRegister(VerifyOtpRequest request) {
                String email = request.getEmail();
                RegistrationOtp rec = registrationOtpRepository.findByEmail(email)
                        .orElseThrow(() -> new AppException(ErrorCode.OTP_INVALID));

                if (rec.getExpiryTime().isBefore(LocalDateTime.now()) || rec.getAttempts() >= MAX_ATTEMPTS) {
                        registrationOtpRepository.delete(rec);
                        throw new AppException(ErrorCode.OTP_INVALID);
                }
                if (!passwordEncoder.matches(request.getOtp(), rec.getOtpHash())) {
                        rec.setAttempts(rec.getAttempts() + 1);
                        registrationOtpRepository.save(rec);
                        throw new AppException(ErrorCode.OTP_INCORRECT);
                }

                // Kiểm tra lại, phòng trường hợp trong 5 phút chờ có người khác đã đăng ký email/phone này
                if (userRepository.existsUserByEmail(rec.getEmail())
                        || userRepository.existsUserByPhone(rec.getPhone())) {
                        registrationOtpRepository.delete(rec);
                        throw new AppException(ErrorCode.USER_EXISTED);
                }

                User user = User.builder()
                        .fullName(rec.getFullName())
                        .email(rec.getEmail())
                        .phone(rec.getPhone())
                        .address(rec.getAddress())
                        .password(rec.getPasswordHash())   // đã hash ở bước 1
                        .role(rec.getRole())
                        .createdAt(LocalDateTime.now())
                        .status(UserStatus.ACTIVE)
                        .avatar(null)
                        .build();

                Cart cart = Cart.builder().user(user).build();
                user.setCart(cart);
                userRepository.save(user);
                User saved = userRepository.findByEmail(user.getEmail()).orElse(null);

                registrationOtpRepository.delete(rec);

                emailService.send(user.getEmail(), "Đăng ký tài khoản Nova Tech thành công",
                        "Xin chào,\n\nTài khoản " + user.getEmail()
                                + " của bạn đã được tạo thành công trên Nova Tech.\n\nCảm ơn bạn đã đăng ký!");

                if(saved == null) return null;
                return UserProfileResponse.builder()
                        .id(saved.getId())
                        .email(saved.getEmail())
                        .phone(saved.getPhone())
                        .fullName(saved.getFullName())
                        .address(saved.getAddress())
                        .role(saved.getRole())
                        .status(saved.getStatus())
                        .avatar(saved.getAvatar())
                        .createAt(saved.getCreatedAt())
                        .build();
        }

@Override
        public LoginResponse login(LoginRequest loginRequest) throws ParseException {
                Authentication authentication;
                if(loginRequest.getEmail() == null) throw new AppException(ErrorCode.EMAIL_REQUIRED);
                if(loginRequest.getPassword() == null) throw new AppException(ErrorCode.PASSWORD_REQUIRED);
                try {
                        authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                        loginRequest.getEmail(), loginRequest.getPassword()));
                } catch (BadCredentialsException e) {
                        throw new AppException(ErrorCode.INVALID_CREDENTIALS);
                } catch (DisabledException | LockedException e) {
                        throw new AppException(ErrorCode.USER_INACTIVE);
                }

                User user = (User) authentication.getPrincipal();

                if (user.getStatus() != UserStatus.ACTIVE) {
                        throw new AppException(ErrorCode.USER_INACTIVE);
                }

                String accessToken = jwtService.generateToken(user);
                String refreshToken = jwtService.refreshToken(user);

                refreshTokenService.saveRefreshToken(user, refreshToken);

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
                try {
                        if (!jwtService.verifyToken(refreshToken)
                                || !"refresh".equals(jwtService.extractType(refreshToken))) {
                                throw new AppException(ErrorCode.INVALID_TOKEN);
                        }
                } catch (ParseException | JOSEException e) {
                        throw new AppException(ErrorCode.INVALID_TOKEN);
                }
                if (jwtBlacklistService.isRevoked(refreshToken)
                        || !refreshTokenService.isTokenValid(refreshToken)) {
                        throw new AppException(ErrorCode.INVALID_TOKEN);
                }

                UUID userId = jwtService.extractUserId(refreshToken);
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                if (user.getStatus() != UserStatus.ACTIVE) {
                        throw new AppException(ErrorCode.USER_INACTIVE);
                }

                String newAccessToken = jwtService.generateToken(user);

                return LoginResponse.builder()
                        .accessToken(newAccessToken)
                        .refreshToken(refreshToken)
                        .build();
        }

        @Override
        public void logout(LogoutRequest request) {
                // Xác định người dùng TRƯỚC khi thu hồi token (token hợp lệ, chưa hết hạn)
                User user = findUserQuietly(request.getAccessToken());
                if (user == null) user = findUserQuietly(request.getRefreshToken());

                revokeQuietly(request.getAccessToken(), false);
                revokeQuietly(request.getRefreshToken(), true);

                // Ghi nhật ký đăng xuất (giống đăng nhập). Lỗi ghi log không được làm hỏng việc đăng xuất.
                if (user != null) {
                        try {
                                auditLogRepository.save(AuditLog.builder()
                                        .user(user)
                                        .action(AuditAction.LOGOUT)
                                        .entityName("User")
                                        .description("User logged out")
                                        .ipAddress(RequestUtils.getClientIp())
                                        .build());
                        } catch (Exception ignored) {
                        }
                }
        }

        // Lấy người dùng từ token. Access token: subject = email; refresh token: subject = userId.
        // Token giả / hết hạn / không đọc được -> null.
        private User findUserQuietly(String token) {
                try {
                        if (token == null || !jwtService.verifyToken(token)) return null;
                        String subject = com.nimbusds.jwt.SignedJWT.parse(token).getJWTClaimsSet().getSubject();
                        if (subject == null) return null;
                        if (subject.contains("@")) return userRepository.findByEmail(subject).orElse(null);
                        return userRepository.findById(java.util.UUID.fromString(subject)).orElse(null);
                } catch (Exception e) {
                        return null;
                }
        }

        private void revokeQuietly(String token, boolean isRefresh) {
                try {
                        if (!jwtService.verifyToken(token)) return;   // token giả hoặc hết hạn thì bỏ qua
                        jwtBlacklistService.revoke(token);
                        if (isRefresh) refreshTokenService.revokeToken(token);
                } catch (ParseException | JOSEException ignored) {
                }
        }

@Override
        @Transactional
        public void forgotPassword(ForgotPasswordRequest request) {
                String email = request.getEmail();

                User user = userRepository.findByEmail(email).orElse(null);
                if (user == null || user.getStatus() != UserStatus.ACTIVE) return;   // không lộ thông tin

                PasswordResetOtp rec = otpRepository.findByEmail(email).orElse(null);
                LocalDateTime now = LocalDateTime.now();
                if (rec != null && rec.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS).isAfter(now)) {
                        return; // chống spam
                }
                if (rec == null) rec = new PasswordResetOtp();

                String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
                rec.setEmail(email);
                rec.setOtpHash(passwordEncoder.encode(otp));
                rec.setCreatedAt(now);
                rec.setExpiryTime(now.plusMinutes(OTP_TTL_MINUTES));
                rec.setAttempts(0);
                otpRepository.save(rec);

                emailService.send(email, "Mã OTP đặt lại mật khẩu Nova Tech",
                        "Mã OTP của bạn là: " + otp + "\nMã có hiệu lực " + OTP_TTL_MINUTES
                                + " phút. Không chia sẻ mã này cho bất kỳ ai.");
        }

        // dontRollbackOn: AppException là RuntimeException nên mặc định sẽ rollback,
        // làm mất việc tăng attempts / xóa OTP hết hạn. Cần giữ lại các thay đổi đó.
        @Override
        @Transactional(dontRollbackOn = AppException.class)
        public void verifyOtpAndResetPassword(VerifyOtpRequest request) {
                String email = request.getEmail();
                PasswordResetOtp rec = otpRepository.findByEmail(email)
                        .orElseThrow(() -> new AppException(ErrorCode.OTP_INVALID));

                if (rec.getExpiryTime().isBefore(LocalDateTime.now()) || rec.getAttempts() >= MAX_ATTEMPTS) {
                        otpRepository.delete(rec);
                        throw new AppException(ErrorCode.OTP_INVALID);
                }
                if (!passwordEncoder.matches(request.getOtp(), rec.getOtpHash())) {
                        rec.setAttempts(rec.getAttempts() + 1);
                        otpRepository.save(rec);
                        throw new AppException(ErrorCode.OTP_INCORRECT);
                }

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

                if(user.getStatus().equals(UserStatus.INACTIVE)) throw new AppException(ErrorCode.USER_INACTIVE);
                String newPassword = generatePassword(10);
                user.setPassword(passwordEncoder.encode(newPassword));
                userRepository.save(user);
                refreshTokenService.revokeAllByUser(user.getId());
                otpRepository.delete(rec);

                emailService.send(email, "Mật khẩu mới của bạn - Nova Tech",
                        "Mật khẩu mới của bạn là: " + newPassword
                                + "\nHãy đăng nhập và đổi mật khẩu ngay tại mục Đổi mật khẩu.");
        }

        private String generatePassword(int length) {
                String upper = "ABCDEFGHJKLMNPQRSTUVWXYZ", lower = "abcdefghijkmnpqrstuvwxyz",
                        digit = "23456789", symbol = "@#$%&*!";
                String all = upper + lower + digit + symbol;
                List<Character> chars = new ArrayList<>();
                for (String set : List.of(upper, lower, digit, symbol)) {
                        chars.add(set.charAt(RANDOM.nextInt(set.length()))); // đảm bảo đủ 4 loại ký tự
                }
                while (chars.size() < length) chars.add(all.charAt(RANDOM.nextInt(all.length())));
                Collections.shuffle(chars, RANDOM);
                StringBuilder sb = new StringBuilder();
                chars.forEach(sb::append);
                return sb.toString();
        }
}