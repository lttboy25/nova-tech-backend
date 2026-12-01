package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.user.ChangePasswordRequest;
import nhom11.nova.dto.user.UpdateProfileRequest;
import nhom11.nova.dto.user.UpdateUserStatusRequest;
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.enums.UserRole;
import nhom11.nova.enums.UserStatus;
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
    public Response<UserProfileResponse> myProfile() {
        return Response.success("Lấy thông tin cá nhân thành công", userService.myProfile());
    }

    @PutMapping("/update")
    public Response<UserProfileResponse> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return Response.success("Cập nhật thông tin cá nhân thành công",
                userService.updateMyProfile(request));
    }

    @PutMapping("/change-password")
    public Response<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(request);
        return Response.success("Đổi mật khẩu thành công", null);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}/inactive-user")
    public Response<UserProfileResponse> inactiveUser(@PathVariable UUID id) {
        UserProfileResponse result = userService.updateUserStatus(
                UpdateUserStatusRequest.builder().id(id).status(UserStatus.INACTIVE).build());
        return Response.success("Vô hiệu hóa tài khoản thành công", result);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}/active-user")
    public Response<UserProfileResponse> activeUser(@PathVariable UUID id) {
        UserProfileResponse result = userService.updateUserStatus(
                UpdateUserStatusRequest.builder().id(id).status(UserStatus.ACTIVE).build());
        return Response.success("Kích hoạt tài khoản thành công", result);
    }

    // Xóa tài khoản khách hàng chưa có đơn hàng (409 nếu đã có đơn, 403 nếu là chính mình / tài khoản quản lý)
    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public Response<Void> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return Response.success("Xóa tài khoản thành công", null);
    }

    // Khi test, dùng câu lệnh này trong MySQL để lấy UUID:
    // SELECT BIN_TO_UUID(user_id) AS user_id FROM users LIMIT 1;
    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/{id}")
    public Response<UserProfileResponse> getUserById(@PathVariable UUID id) {
        return Response.success("Lấy thông tin người dùng thành công", userService.getUserById(id));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping
    public Response<Page<UserProfileResponse>> getUsers(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) UserRole role,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.success("Lấy danh sách người dùng thành công",
                userService.getUsers(keyword, role, page, size));
    }
}
