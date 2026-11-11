package nhom11.nova.util;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class FileStorageUtil {

    private static final String FOLDER = "nova/brands";

    private final Cloudinary cloudinary;   // bean tạo trong CloudinaryConfig

    /** Upload logo lên Cloudinary, trả về link https để lưu vào DB. */
    public String storeLogo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", FOLDER, "resource_type", "image"));
            return (String) result.get("secure_url");
        } catch (IOException e) {
            log.error("Lỗi khi upload logo: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED, "Không thể lưu file logo");
        }
    }

    /** Xóa ảnh trên Cloudinary theo link đã lưu. Link cũ dạng "uploads/..." thì bỏ qua. */
    public void deleteFile(String logoUrl) {
        String publicId = extractPublicId(logoUrl);
        if (publicId == null) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (IOException e) {
            log.error("Không thể xóa logo {}: {}", logoUrl, e.getMessage());
        }
    }

    // https://res.cloudinary.com/<cloud>/image/upload/v123/nova/brands/abc.png -> nova/brands/abc
    private String extractPublicId(String url) {
        if (url == null || !url.contains("/upload/")) {
            return null;
        }
        String path = url.substring(url.indexOf("/upload/") + "/upload/".length());
        path = path.replaceFirst("^v\\d+/", "");
        int dot = path.lastIndexOf('.');
        return dot > 0 ? path.substring(0, dot) : path;
    }
}