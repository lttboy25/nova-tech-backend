package nhom11.nova.util;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
@Slf4j
public class FileStorageUtil {

    private static final String UPLOAD_DIR = "uploads/brands/";

    public String storeLogo(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            Path dir = Paths.get(UPLOAD_DIR);
            Files.createDirectories(dir);

            String extension = "";
            String original = file.getOriginalFilename();
            if (original != null && original.contains(".")) {
                extension = original.substring(original.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID() + extension;
            Path target = dir.resolve(fileName);

            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target);
            }

            return target.toString().replace("\\", "/");
        } catch (IOException e) {
            log.error("Lỗi khi lưu logo: {}", e.getMessage(), e);
            throw new AppException(ErrorCode.IMAGE_UPLOAD_FAILED, "Không thể lưu file logo");
        }
    }

    public void deleteFile(String logoPath) {
        if (logoPath == null || logoPath.isBlank()) {
            return;
        }
        try {
            String fileName = Paths.get(logoPath).getFileName().toString();
            Path target = Paths.get(UPLOAD_DIR).resolve(fileName);
            Files.deleteIfExists(target);
        } catch (IOException e) {
            // Lỗi xóa file chỉ ghi log, không làm hỏng request
            log.error("Không thể xóa file logo {}: {}", logoPath, e.getMessage());
        }
    }
}