package nhom11.nova.exception.productImage;

import java.util.UUID;

public class MaxImageCountExceededException extends RuntimeException {
    public MaxImageCountExceededException(UUID productId, int max) {
        super("Sản phẩm " + productId + " đã đạt tối đa " + max + " ảnh");
    }
}
