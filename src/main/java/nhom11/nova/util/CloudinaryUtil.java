package nhom11.nova.util;

import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CloudinaryUtil {

    // ví dụ: https://res.cloudinary.com/namvycpr/
    private final String prefix;

    // Spring đọc cloud-name từ application.properties rồi truyền vào constructor
    public CloudinaryUtil(@Value("${cloudinary.cloud-name}") String cloudName) {
        this.prefix = "https://res.cloudinary.com/" + cloudName + "/";
    }

    /**
     * Thêm tiền tố Cloudinary vào đường dẫn ảnh.
     * Vào : image/upload/v1731400000/abc123.jpg
     * Ra  : https://res.cloudinary.com/namvycpr/image/upload/v1731400000/abc123.jpg
     */
    public String addPrefix(String path) {

        // rỗng thì không hợp lệ
        if (path == null || path.isBlank()) {
            throw new AppException(ErrorCode.INVALID_IMAGE_URL);
        }

        // FE lỡ gửi nguyên URL đầy đủ, hoặc cố chui ra ngoài thư mục bằng ".." thì từ chối
        if (path.startsWith("http") || path.contains("..")) {
            throw new AppException(ErrorCode.INVALID_IMAGE_URL);
        }

        // bỏ dấu "/" ở đầu nếu có, tránh bị "//"
        if (path.startsWith("/")) {
            path = path.substring(1);
        }

        return prefix + path;
    }
}

