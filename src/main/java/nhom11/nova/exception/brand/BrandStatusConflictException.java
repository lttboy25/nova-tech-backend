package nhom11.nova.exception.brand;

/**
 * MODULE 3/4 — ném khi đổi sang đúng trạng thái brand đang có,
 * hoặc khi trạng thái brand không cho phép một thao tác (vd thêm sản phẩm).
 */
public class BrandStatusConflictException extends RuntimeException {
    public BrandStatusConflictException(String message) {
        super(message);
    }
}
