package nhom11.nova.exception.product;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(UUID productId) {
        super("Không tìm thấy sản phẩm với id: " + productId);
    }
}
