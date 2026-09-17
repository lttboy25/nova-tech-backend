package nhom11.nova.user.control;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.user.dto.ChangePasswordRequest;
import nhom11.nova.user.dto.UpdateProfileRequest;
import nhom11.nova.user.dto.UserProfileResponse;
import nhom11.nova.user.service.UserService;
import org.springframework.web.bind.annotation.*;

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
}
