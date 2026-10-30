package nhom11.nova.exception.category;

import java.util.UUID;

/**
 * MODULE 6 — ném khi không tìm thấy category theo id.
 * Lưu ý: đồng đội (module category) có thể đã có exception tương đương của riêng họ.
 * Kiểm tra tránh trùng lặp khi merge lại.
 */
public class CategoryNotFoundException extends RuntimeException {
    public CategoryNotFoundException(UUID categoryId) {
        super("Không tìm thấy danh mục với id: " + categoryId);
    }
}
