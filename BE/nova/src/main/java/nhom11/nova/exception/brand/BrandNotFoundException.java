package nhom11.nova.exception.brand;

import java.util.UUID;

/**
 * MODULE 2 — ném khi không tìm thấy brand theo id.
 */
public class BrandNotFoundException extends RuntimeException {
    public BrandNotFoundException(UUID brandId) {
        super("Không tìm thấy thương hiệu với id: " + brandId);
    }
}
