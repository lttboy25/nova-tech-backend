package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.enums.UserRole;
import nhom11.nova.enums.UserStatus;
import nhom11.nova.dto.user.ChangePasswordRequest;
import nhom11.nova.dto.user.UpdateProfileRequest;
import nhom11.nova.dto.user.UpdateUserStatusRequest;
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.service.impl.UserServiceImpl;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserServiceImpl userService;

    @GetMapping("/my")
    public Responsed<UserProfileResponse> myProfile() {
        return userService.myProfile();
    }

    @PutMapping("/update")
    public Responsed<UserProfileResponse> updateMyProfile(@RequestBody UpdateProfileRequest updateProfileRequest) {
        return userService.updateMyProfile(updateProfileRequest);
    }

    @PutMapping("/change-password")
    public Responsed<Void> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest) {
        return userService.changePassword(changePasswordRequest);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/inactive-user")
    public Responsed<UserProfileResponse> inactiveUser(@RequestBody UUID id) {
        return userService.updateUserStatus(
                UpdateUserStatusRequest.builder()
                        .id(id)
                        .status(UserStatus.INACTIVE)
                        .build());
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/active-user")
    public Responsed<UserProfileResponse> activeUser(@RequestBody UUID id) {
        return userService.updateUserStatus(
                UpdateUserStatusRequest.builder()
                        .id(id)
                        .status(UserStatus.ACTIVE)
                        .build());
    }

    // When test use this to select in mySQL to get ID hex
    // SELECT BIN_TO_UUID(user_id) AS user_id FROM users LIMIT 1;
    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/{id}")
    public Responsed<UserProfileResponse> getUserById(@PathVariable UUID id) {
        return userService.getUserById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<Page<UserProfileResponse>> getUsers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) UserRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return userService.getUsers(
                keyword,
                role,
                page,
                size);
    }
}
