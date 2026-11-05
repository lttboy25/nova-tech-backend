package nhom11.nova.exception.brand;

/**
 * MODULE 7 — ném khi cố xóa brand còn sản phẩm.
 */
public class BrandInUseException extends RuntimeException {
    public BrandInUseException(String message) {
        super(message);
    }
}
