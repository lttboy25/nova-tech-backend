package nhom11.nova.service;

import nhom11.nova.entity.Product;

import java.util.UUID;

public interface ProductIngestionService {
    // Admin gọi: nạp lại TOÀN BỘ
    int reindexAll();

    // Lúc khởi động: chỉ nạp sản phẩm CHƯA có trong vector store
    int indexMissing();

    void index(Product p);

    // Không đặt tên remove*/delete*: AuditLogAspect sẽ ghi nhật ký cho lời gọi chạy nền (không có người dùng)
    void unindex(UUID productId);
}
