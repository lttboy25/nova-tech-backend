package nhom11.nova.service;

import nhom11.nova.dto.auth.request.*;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.user.UserProfileResponse;

import java.text.ParseException;

public interface AuthenticationService {
    void registerManager(RegisterRequest registerRequest);

    void registerCustomer(RegisterRequest registerRequest);

    UserProfileResponse verifyRegister(VerifyOtpRequest request);

    LoginResponse login(LoginRequest loginRequest) throws ParseException;

    LoginResponse refresh(RefreshTokenRequest request) throws ParseException;

    void logout(LogoutRequest request) throws ParseException;

    void forgotPassword(ForgotPasswordRequest request);

    void verifyOtpAndResetPassword(VerifyOtpRequest request);
}
