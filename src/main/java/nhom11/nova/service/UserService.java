package nhom11.nova.service;

import nhom11.nova.dto.user.*;
import nhom11.nova.entity.User;
import nhom11.nova.enums.UserRole;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface UserService {
    User getCurrentUser();

    UserProfileResponse myProfile();

    UserProfileResponse updateMyProfile(UpdateProfileRequest request);

    void changePassword(ChangePasswordRequest request);

    UserProfileResponse updateUserStatus(UpdateUserStatusRequest request);

    UserProfileResponse getUserById(UUID id);

    Page<UserProfileResponse> getUsers(String keyword, UserRole role, int page, int size);

    /** Manager xóa tài khoản khách hàng chưa có đơn hàng nào. */
    void deleteUser(UUID id);
}
