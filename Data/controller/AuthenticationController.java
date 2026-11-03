package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.request.*;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.auth.response.Response; // Đổi sang Response mới
import nhom11.nova.dto.auth.response.UserRespones;
import nhom11.nova.service.impl.AuthenticationServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationServiceImpl authenticationService;

    @PostMapping("/register")
    public Response<UserRespones> registerCustomer(@RequestBody RegisterRequest registerRequest) {
        UserRespones result = authenticationService.registerCustomer(registerRequest);
        return Response.success("Đăng ký tài khoản thành công", result);
    }

    @PostMapping("/register-manager")
    public Response<UserRespones> registerManager(@RequestBody RegisterRequest registerRequest) {
        UserRespones result = authenticationService.registerManager(registerRequest);
        return Response.success("Đăng ký quản lý thành công", result);
    }

    @PostMapping("/login")
    public Response<LoginResponse> login(@RequestBody LoginRequest loginRequest) throws ParseException {
        LoginResponse result = authenticationService.login(loginRequest);
        return Response.success("Đăng nhập thành công", result);
    }

    @PostMapping("/refresh")
    public Response<LoginResponse> refresh(@RequestBody RefreshTokenRequest request) throws ParseException {
        LoginResponse loginResponse = authenticationService.refresh(request);
        return Response.success("Làm mới token thành công", loginResponse);
    }

    @PostMapping("/logout")
    public Response<Void> logout(@RequestBody RefreshTokenRequest request) throws ParseException {
        authenticationService.logout(request);
        return Response.success("Logout successful", null);
    }

    @PostMapping("/forgot-password")
    public Response<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authenticationService.forgotPassword(request);
        return Response.success("Nếu email tồn tại, mã OTP đã được gửi", null);
    }

    @PostMapping("/verify-otp")
    public Response<Void> verifyOtp(@RequestBody VerifyOtpRequest request) {
        authenticationService.verifyOtpAndResetPassword(request);
        return Response.success("Mật khẩu mới đã được gửi về email của bạn", null);
    }
}