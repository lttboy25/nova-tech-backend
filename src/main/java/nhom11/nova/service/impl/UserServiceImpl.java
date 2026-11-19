package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.user.ChangePasswordRequest;
import nhom11.nova.dto.user.UpdateProfileRequest;
import nhom11.nova.dto.user.UpdateUserStatusRequest;
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.entity.User;
import nhom11.nova.enums.UserRole;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.CloudinaryService;
import nhom11.nova.service.UserService;
import nhom11.nova.util.CloudinaryUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryUtil cloudinaryUtil;
    private final CloudinaryService cloudinaryService;

    @Override
    public User getCurrentUser() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = jwt.getSubject();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    @Override
    public UserProfileResponse myProfile() {
        return toResponse(getCurrentUser());
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(UpdateProfileRequest request) {
        User user = getCurrentUser();
        log.warn("Ten nguoi dung truyen vao: {}", request.getFullName());
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getAddress() != null) {
            user.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        // Chỉ đổi ảnh khi FE có gửi avatar
        String oldPublicId = null;
        boolean changeAvatar = request.getAvatar() != null && !request.getAvatar().isBlank();

        if (changeAvatar) {
            if (request.getPublicId() == null || request.getPublicId().isBlank()) {
                throw new AppException(ErrorCode.PUBLIC_ID_REQUIRED);
            }
            oldPublicId = user.getPublicId();
            user.setAvatar(cloudinaryUtil.addPrefix(request.getAvatar()));
            user.setPublicId(request.getPublicId());
        }

        userRepository.save(user);

        // Xóa ảnh cũ sau khi đã lưu ảnh mới
        if (changeAvatar && oldPublicId != null && !oldPublicId.isBlank()
                && !oldPublicId.equals(request.getPublicId())) {
            cloudinaryService.delete(oldPublicId);
        }

        return toResponse(user);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        User user = getCurrentUser();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public UserProfileResponse updateUserStatus(UpdateUserStatusRequest request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        User current = getCurrentUser();
        if(user.getId().equals(current.getId())) {
            throw new AppException(ErrorCode.CANNOT_UPDATE_SELF_STATUS);
        }

        user.setStatus(request.getStatus());
        userRepository.save(user);

        return toResponse(user);
    }

    @Override
    public UserProfileResponse getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        return toResponse(user);
    }

    @Override
    public Page<UserProfileResponse> getUsers(String keyword, UserRole role, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return userRepository
                .searchUsers(keyword == null ? "" : keyword.trim(), role, pageable)
                .map(this::toResponse);
    }

    private UserProfileResponse toResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phone(user.getPhone())
                .fullName(user.getFullName())
                .address(user.getAddress())
                .status(user.getStatus())
                .role(user.getRole())
                .createAt(user.getCreatedAt())
                .avatar(user.getAvatar())
                .build();
    }
}
