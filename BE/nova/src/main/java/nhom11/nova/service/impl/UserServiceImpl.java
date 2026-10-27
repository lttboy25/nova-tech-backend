package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.entity.User;
import nhom11.nova.enums.UserRole;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.dto.user.ChangePasswordRequest;
import nhom11.nova.dto.user.UpdateUserStatusRequest;
import nhom11.nova.dto.user.UpdateProfileRequest;
import nhom11.nova.dto.user.UserProfileResponse;

import java.util.UUID;

import nhom11.nova.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        public User getCurrentUser() {
                SecurityContext sch = SecurityContextHolder.getContext();

                Jwt jwt = (Jwt) sch.getAuthentication().getPrincipal();

                String email = jwt.getSubject();

                User userFinded = userRepository.findByEmail(email).orElseThrow(
                                () -> new RuntimeException("User not found"));
                if (userFinded != null)
                        return userFinded;

                return null;
        }

        @Override
        public Responsed<UserProfileResponse> myProfile() {

                User userFinded = getCurrentUser();

                if (userFinded != null) {
                        return Responsed.<UserProfileResponse>builder()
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

                                                                        .build())
                                        .build();
                }
                return Responsed.<UserProfileResponse>builder()
                                .code(404)
                                .message("User not found")
                                .result(null)
                                .build();

        }

        @Override
        public Responsed<UserProfileResponse> updateMyProfile(UpdateProfileRequest updateProfileRequest) {

                User userFinded = getCurrentUser();

                if (userFinded != null) {
                        userFinded.setFullName(updateProfileRequest.getFullName());
                        userFinded.setUsername(updateProfileRequest.getUsername());
                        userFinded.setAddress(updateProfileRequest.getAddress());
                        userFinded.setPhone(updateProfileRequest.getPhone());
                        userRepository.save(userFinded);

                        return Responsed.<UserProfileResponse>builder()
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
                                                                        .build())
                                        .build();
                }
                return Responsed.<UserProfileResponse>builder()
                                .code(404)
                                .message("User not found")
                                .result(null)
                                .build();

        }

        @Override
        public Responsed<Void> changePassword(ChangePasswordRequest changePasswordRequest) {
                User user = getCurrentUser();

                boolean isOldPasswordCorrect = passwordEncoder.matches(
                                changePasswordRequest.getOldPassword(),
                                user.getPassword());

                if (!isOldPasswordCorrect) {
                        return Responsed.<Void>builder()
                                        .code(400)
                                        .message("Your current password is incorrect")
                                        .result(null)
                                        .build();
                }

                user.setPassword(passwordEncoder.encode(changePasswordRequest.getNewPassword()));

                userRepository.save(user);

                return Responsed.<Void>builder()
                                .code(200)
                                .message("Password changed successfully")
                                .result(null)
                                .build();
        }

        @Override
        public Responsed<UserProfileResponse> updateUserStatus(
                UpdateUserStatusRequest updateAccountStatusRequestupdateProfileRequest) {
                User userFinded = userRepository.findById(updateAccountStatusRequestupdateProfileRequest.getId())
                                .orElseThrow(() -> new RuntimeException("User not found"));
                userFinded.setStatus(updateAccountStatusRequestupdateProfileRequest.getStatus());
                userRepository.save(userFinded);

                return Responsed.<UserProfileResponse>builder()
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
                                                                .build())
                                .build();

        }

        @Override
        public Responsed<UserProfileResponse> getUserById(UUID id) {
                User userFinded = userRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                System.out.println(userFinded.getPhone());
                System.out.println(userFinded.getUsername());
                return Responsed.<UserProfileResponse>builder()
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
                                                                .build())
                                .build();
        }

        @Override
        public Responsed<Page<UserProfileResponse>> getUsers(
                String keyword,
                UserRole role,
                int page,
                int size) {

                Pageable pageable = PageRequest.of(
                                page,
                                size,
                                Sort.by("createdAt").descending());

                Page<User> users = userRepository.searchUsers(
                                keyword == null ? "" : keyword.trim(),
                                role,
                                pageable);

                Page<UserProfileResponse> result = users.map(user -> UserProfileResponse.builder()
                                .email(user.getEmail())
                                .username(user.getUsername())
                                .phone(user.getPhone())
                                .fullName(user.getFullName())
                                .address(user.getAddress())
                                .status(user.getStatus())
                                .role(user.getRole())
                                .createAt(user.getCreatedAt())
                                .build());

                return Responsed.<Page<UserProfileResponse>>builder()
                                .code(200)
                                .message("Get users successfully")
                                .result(result)
                                .build();
        }

}
