package nhom11.nova.user.service;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.entity.User;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.user.dto.ChangePasswordRequest;
import nhom11.nova.user.dto.UpdateUserStatusRequest;
import nhom11.nova.user.dto.UpdateProfileRequest;
import nhom11.nova.user.dto.UserProfileResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public Response<UserProfileResponse> myProfile() {
        SecurityContext sch =  SecurityContextHolder.getContext();

        Jwt jwt = (Jwt) sch.getAuthentication().getPrincipal();

        String email = jwt.getSubject();

        User userFinded = userRepository.findByEmail(email).orElseThrow(
                () -> new RuntimeException("User not found")
        );

        if(userFinded!=null){
            return Response.<UserProfileResponse>builder()
                    .code(200)
                    .message("")
                    .result(
                            UserProfileResponse
                                    .builder()
                                    .email(userFinded.getEmail())
                                    .username(userFinded.getUsername())
                                    .phone(userFinded.getPhone())
                                    .fullName(userFinded.getFullName())
                                    .address(userFinded.getAddress())
                                    .status(userFinded.getStatus())
                                    .role(userFinded.getRole())
                                    .createAt(userFinded.getCreatedAt())

                                    .build()
                    )
                    .build();
        }
            return Response.<UserProfileResponse>builder()
                    .code(404)
                    .message("User not found")
                    .result(null)
                    .build();


    }

    public Response<UserProfileResponse> updateMyProfile(UpdateProfileRequest updateProfileRequest) {
        SecurityContext sch =  SecurityContextHolder.getContext();

        Jwt jwt = (Jwt) sch.getAuthentication().getPrincipal();

        String email = jwt.getSubject();

        User userFinded = userRepository.findByEmail(email).orElseThrow(
                () -> new RuntimeException("User not found")
        );

        if(userFinded!=null){
            userFinded.setFullName(updateProfileRequest.getFullName());
            userFinded.setUsername(updateProfileRequest.getUsername());
            userFinded.setAddress(updateProfileRequest.getAddress());
            userFinded.setPhone(updateProfileRequest.getPhone());
            userRepository.save(userFinded);

            return Response.<UserProfileResponse>builder()
                    .code(200)
                    .message("")
                    .result(
                            UserProfileResponse
                                    .builder()
                                    .email(userFinded.getEmail())
                                    .username(updateProfileRequest.getUsername())
                                    .phone(userFinded.getPhone())
                                    .fullName(userFinded.getFullName())
                                    .address(userFinded.getAddress())
                                    .status(userFinded.getStatus())
                                    .role(userFinded.getRole())
                                    .createAt(userFinded.getCreatedAt())
                                    .build()
                    )
                    .build();
        }
        return Response.<UserProfileResponse>builder()
                .code(404)
                .message("User not found")
                .result(null)
                .build();


    }

    public Response<Void> changePassword(ChangePasswordRequest changePasswordRequest) {
        SecurityContext sch = SecurityContextHolder.getContext();

        Jwt jwt = (Jwt) sch.getAuthentication().getPrincipal();

        String email = jwt.getSubject();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        boolean isOldPasswordCorrect = passwordEncoder.matches(
                changePasswordRequest.getOldPassword(),
                user.getPassword()
        );

        if (!isOldPasswordCorrect) {
            return Response.<Void>builder()
                    .code(400)
                    .message("Your current password is incorrect")
                    .result(null)
                    .build();
        }

        user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));

        userRepository.save(user);

        return Response.<Void>builder()
                .code(200)
                .message("Password changed successfully")
                .result(null)
                .build();
    }

    public Response<UserProfileResponse> updateUserStatus(UpdateUserStatusRequest updateAccountStatusRequestupdateProfileRequest) {
        User userFinded = userRepository.findById(updateAccountStatusRequestupdateProfileRequest.getId())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );
        userFinded.setStatus(updateAccountStatusRequestupdateProfileRequest.getStatus());
        userRepository.save(userFinded);

        return Response.<UserProfileResponse>builder()
                .code(200)
                .message("")
                .result(
                        UserProfileResponse
                                .builder()
                                .email(userFinded.getEmail())
                                .username(userFinded.getUsername())
                                .phone(userFinded.getPhone())
                                .fullName(userFinded.getFullName())
                                .address(userFinded.getAddress())
                                .status(userFinded.getStatus())
                                .role(userFinded.getRole())
                                .createAt(userFinded.getCreatedAt())
                                .build()
                )
                .build();

    }
}
