package nhom11.nova.service;

import nhom11.nova.dto.auth.request.*;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.auth.response.UserRespones;

import java.text.ParseException;

public interface AuthenticationService {
    UserRespones registerManager(RegisterRequest registerRequest);

    UserRespones registerCustomer(RegisterRequest registerRequest);

    LoginResponse login(LoginRequest loginRequest) throws ParseException;

    LoginResponse refresh(RefreshTokenRequest request) throws ParseException;

    void logout(RefreshTokenRequest request) throws ParseException;

    void forgotPassword(ForgotPasswordRequest request);

    void verifyOtpAndResetPassword(VerifyOtpRequest request);
}
