package nhom11.nova.exception.product;

import java.util.UUID;

public class ProductDeletedException extends RuntimeException {
    public ProductDeletedException(UUID productId) {
        super("Sản phẩm " + productId + " đã bị xóa, không thể đổi trạng thái bán");
    }}
