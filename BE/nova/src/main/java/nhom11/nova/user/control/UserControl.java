package nhom11.nova.user.control;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.user.dto.UserProfileResponse;
import nhom11.nova.user.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserControl {

    private final UserService userService;

    @GetMapping("/my")
    public Response<UserProfileResponse> myProfile() {
        return userService.myProfile();
    }
}
