package nhom11.nova.exception.productImage;

import java.util.UUID;

public class ImageUploadFailedException extends RuntimeException {
    public ImageUploadFailedException(UUID productId, String reason) {
        super("Upload ảnh thất bại cho sản phẩm " + productId + ": " + reason);
    }
}
