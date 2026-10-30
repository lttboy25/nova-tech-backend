package nhom11.nova.exception.brand;

/**
 * MODULE 1 (suy luận lại) — ném khi tạo/sửa brand trùng tên.
 */
public class BrandAlreadyExistsException extends RuntimeException {
    public BrandAlreadyExistsException(String brandName) {
        super("Thương hiệu '" + brandName + "' đã tồn tại");
    }
}
