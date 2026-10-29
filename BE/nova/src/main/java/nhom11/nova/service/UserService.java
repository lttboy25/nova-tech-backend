package nhom11.nova.service;

import nhom11.nova.dto.auth.response.Responsed;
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

    Responsed<UserProfileResponse> myProfile();

    Responsed<UserProfileResponse> updateMyProfile(UpdateProfileRequest updateProfileRequest);

    Responsed<Void> changePassword(ChangePasswordRequest changePasswordRequest);

    Responsed<UserProfileResponse> updateUserStatus(
            UpdateUserStatusRequest updateAccountStatusRequestupdateProfileRequest);

    Responsed<UserProfileResponse> getUserById(UUID id);

    Responsed<Page<UserProfileResponse>> getUsers(
            String keyword,
            UserRole role,
            int page,
            int size);
}
