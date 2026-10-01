package nhom11.nova.exception.productImage;

import java.util.UUID;

public class ProductImageNotFoundException extends RuntimeException {
    public ProductImageNotFoundException(UUID productId, UUID imageId) {
        super("Không tìm thấy ảnh " + imageId + " thuộc sản phẩm " + productId);
    }
}
