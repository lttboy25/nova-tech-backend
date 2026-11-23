package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.request.*;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.auth.response.Response; // Đổi sang Response mới
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.service.impl.AuthenticationServiceImpl;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationServiceImpl authenticationService;

    @PostMapping("/register")
    public Response<Void> registerCustomer(@Valid @RequestBody RegisterRequest registerRequest) {
        authenticationService.registerCustomer(registerRequest);
        return Response.success("Mã OTP đã được gửi về email, vui lòng xác nhận để hoàn tất đăng ký", null);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/register-manager")
    public Response<Void> registerManager(@Valid @RequestBody RegisterRequest registerRequest) {
        authenticationService.registerManager(registerRequest);
        return Response.success("Mã OTP đã được gửi về email, vui lòng xác nhận để hoàn tất đăng ký quản lý", null);
    }

    @PostMapping("/register/verify")
    public Response<UserProfileResponse> verifyRegister(@Valid @RequestBody VerifyOtpRequest request) {
        UserProfileResponse result = authenticationService.verifyRegister(request);
        return Response.success("Đăng ký tài khoản thành công", result);
    }

    @PostMapping("/login")
    public Response<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) throws ParseException {
        LoginResponse result = authenticationService.login(loginRequest);
        return Response.success("Đăng nhập thành công", result);
    }

    @PostMapping("/refresh")
    public Response<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) throws ParseException {
        LoginResponse loginResponse = authenticationService.refresh(request);
        return Response.success("Làm mới token thành công", loginResponse);
    }

    @PostMapping("/logout")
    public Response<Void> logout(@Valid @RequestBody LogoutRequest request) throws ParseException {
        authenticationService.logout(request);
        return Response.success("Logout successful", null);
    }

    @PostMapping("/forgot-password")
    public Response<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authenticationService.forgotPassword(request);
        return Response.success("Nếu email tồn tại, mã OTP đã được gửi", null);
    }

    @PostMapping("/verify-otp")
    public Response<Void> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authenticationService.verifyOtpAndResetPassword(request);
        return Response.success("Mật khẩu mới đã được gửi về email của bạn", null);
    }
}