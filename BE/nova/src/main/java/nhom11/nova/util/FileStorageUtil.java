package nhom11.nova.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * MODULE 1 (storeLogo, suy luận lại — MỨC ĐỘ TIN CẬY THẤP, đối chiếu kỹ)
 * MODULE 2 (deleteFile, đã xác nhận qua hội thoại)
 */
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
            Files.copy(file.getInputStream(), target);

            return target.toString().replace("\\", "/");
        } catch (IOException e) {
            log.error("Lỗi khi lưu logo: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể lưu file logo", e);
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
            // Lỗi xóa file chỉ ghi log, không làm hỏng request (bài học module 2)
            log.error("Không thể xóa file logo {}: {}", logoPath, e.getMessage());
        }
    }
}
