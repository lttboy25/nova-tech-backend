package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.user.ChangePasswordRequest;
import nhom11.nova.dto.user.UpdateProfileRequest;
import nhom11.nova.dto.user.UpdateUserStatusRequest;
import nhom11.nova.dto.user.UserProfileResponse;
import nhom11.nova.entity.User;
import nhom11.nova.enums.UserRole;
import nhom11.nova.enums.UserStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.CloudinaryService;
import nhom11.nova.service.RefreshTokenService;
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
    private final RefreshTokenService refreshTokenService;
    private static final String AVATAR_FOLDER = "avatars/";

    @Override
    public User getCurrentUser() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String email = jwt.getSubject();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AppException(ErrorCode.USER_INACTIVE);
        }
        return user;
    }

    @Override
    public UserProfileResponse myProfile() {
        return toResponse(getCurrentUser());
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyProfile(UpdateProfileRequest request) {
        User user = getCurrentUser();
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getPhone() != null && !request.getPhone().equals(user.getPhone())) {
            if (userRepository.existsUserByPhone(request.getPhone())) {
                throw new AppException(ErrorCode.USER_EXISTED);
            }
            user.setPhone(request.getPhone());
        }
        // null = không đổi; chuỗi rỗng = xóa địa chỉ
        if (request.getAddress() != null) {
            String address = request.getAddress().trim();
            user.setAddress(address.isEmpty() ? null : address);
        }
        // Chỉ đổi ảnh khi FE có gửi avatar
        String oldPublicId = null;
        boolean changeAvatar = request.getAvatar() != null && !request.getAvatar().isBlank();

        if (changeAvatar) {
            String publicId = request.getPublicId();
            if (publicId == null || publicId.isBlank()) {
                throw new AppException(ErrorCode.PUBLIC_ID_REQUIRED);
            }
            // publicId phải nằm trong thư mục avatar và khớp với đường dẫn ảnh
            if (!publicId.startsWith(AVATAR_FOLDER) || !request.getAvatar().contains(publicId)) {
                throw new AppException(ErrorCode.INVALID_IMAGE_URL);
            }
            oldPublicId = user.getPublicId();
            user.setAvatar(cloudinaryUtil.addPrefix(request.getAvatar()));
            user.setPublicId(publicId);
        }

        userRepository.save(user);

        if (changeAvatar && oldPublicId != null && !oldPublicId.isBlank()
                && !oldPublicId.equals(request.getPublicId())) {
            try {
                cloudinaryService.delete(oldPublicId);
            } catch (Exception e) {
                log.warn("Không xóa được ảnh cũ {}", oldPublicId, e);
            }
        }
        return toResponse(user);
    }

    @Transactional
    @Override
    public void changePassword(ChangePasswordRequest request) {
        User user = getCurrentUser();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllByUser(user.getId());
    }

    @Transactional
    @Override
    public UserProfileResponse updateUserStatus(UpdateUserStatusRequest request) {
        User user = userRepository.findById(request.getId())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        User current = getCurrentUser();
        if(user.getId().equals(current.getId())) {
            throw new AppException(ErrorCode.CANNOT_UPDATE_SELF_STATUS);
        }

        if (request.getStatus() == UserStatus.INACTIVE) {
            refreshTokenService.revokeAllByUser(user.getId());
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
        if (page < 0 || size < 1 || size > 100) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE);
        }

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
