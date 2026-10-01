package nhom11.nova.service;

import nhom11.nova.dto.auth.request.LoginRequest;
import nhom11.nova.dto.auth.request.RefreshTokenRequest;
import nhom11.nova.dto.auth.request.UserCreateRequest;
import nhom11.nova.dto.auth.response.LoginResponse;
import nhom11.nova.dto.auth.response.UserRespones;

import java.text.ParseException;

public interface AuthenticationService {
    UserRespones register(UserCreateRequest userCreateRequest);

    LoginResponse login(LoginRequest loginRequest) throws ParseException;

    LoginResponse refresh(RefreshTokenRequest request) throws ParseException;

    void logout(RefreshTokenRequest request) throws ParseException;
}
