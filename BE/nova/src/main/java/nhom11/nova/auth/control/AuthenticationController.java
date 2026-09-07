package nhom11.nova.auth.control;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.request.LoginRequest;
import nhom11.nova.auth.dto.request.RefreshTokenRequest;
import nhom11.nova.auth.dto.request.UserCreateRequest;
import nhom11.nova.auth.dto.response.LoginResponse;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.auth.dto.response.UserRespones;
import nhom11.nova.auth.service.AuthenticationService;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public Response<UserRespones> register(@RequestBody UserCreateRequest userCreateRequest) {
        return Response.<UserRespones>builder()
                .result(authenticationService.register(userCreateRequest))
                .build();
    }

    @PostMapping("/login")
    public Response<LoginResponse> login(@RequestBody LoginRequest loginRequest) throws ParseException {
        return Response.<LoginResponse>builder()
                .result(authenticationService.login(loginRequest))
                .build();
    }

    @PostMapping("/refresh")
    public Response<LoginResponse> refresh(@RequestBody RefreshTokenRequest request) throws ParseException {
        LoginResponse loginResponse = authenticationService.refresh(request);

        return Response.<LoginResponse>builder()
                .result(loginResponse)
                .build();
    }

    @PostMapping("/logout")
    public Response<Void> logout(@RequestBody RefreshTokenRequest request) throws ParseException {
        authenticationService.logout(request);

        return Response.<Void>builder()
                .message("Logout successful")
                .build();
    }
}