package nhom11.nova.service;

import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.user.ChangePasswordRequest;
import nhom11.nova.dto.user.UpdateProfileRequest;
import nhom11.nova.dto.user.UpdateUserStatusRequest;
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.entity.User;
import nhom11.nova.enums.UserRole;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface UserService {
    User getCurrentUser();

    Response<UserProfileResponse> myProfile();

    Response<UserProfileResponse> updateMyProfile(UpdateProfileRequest updateProfileRequest);

    Response<Void> changePassword(ChangePasswordRequest changePasswordRequest);

    Response<UserProfileResponse> updateUserStatus(
            UpdateUserStatusRequest updateAccountStatusRequestupdateProfileRequest);

    Response<UserProfileResponse> getUserById(UUID id);

    Response<Page<UserProfileResponse>> getUsers(
            String keyword,
            UserRole role,
            int page,
            int size);
}
