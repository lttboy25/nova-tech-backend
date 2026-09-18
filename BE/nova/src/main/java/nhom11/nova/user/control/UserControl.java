package nhom11.nova.user.control;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.enums.UserStatus;
import nhom11.nova.user.dto.ChangePasswordRequest;
import nhom11.nova.user.dto.UpdateProfileRequest;
import nhom11.nova.user.dto.UpdateUserStatusRequest;
import nhom11.nova.user.dto.UserProfileResponse;
import nhom11.nova.user.service.UserService;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserControl {

    private final UserService userService;

    @GetMapping("/my")
    public Response<UserProfileResponse> myProfile() {
        return userService.myProfile();
    }

    @PutMapping("/update")
    public Response<UserProfileResponse> updateMyProfile(@RequestBody UpdateProfileRequest updateProfileRequest) {
        return userService.updateMyProfile(updateProfileRequest);
    }

    @PutMapping("/change-password")
    public Response<Void> changePassword(@RequestBody ChangePasswordRequest changePasswordRequest) {
        return userService.changePassword(changePasswordRequest);
    }

//   When test use this to select in mySQL to get ID hex "SELECT BIN_TO_UUID(user_id) AS user_id FROM users LIMIT 1;"
    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/inactive-user")
    public Response<UserProfileResponse> inactiveUser(@RequestBody UUID id) {
        return userService.updateUserStatus(
                UpdateUserStatusRequest.builder()
                        .id(id)
                        .status(UserStatus.INACTIVE)
                        .build()
        );
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/active-user")
    public Response<UserProfileResponse> activeUser(@RequestBody UUID id) {
        return userService.updateUserStatus(
                UpdateUserStatusRequest.builder()
                        .id(id)
                        .status(UserStatus.ACTIVE)
                        .build()
        );
    }
}
