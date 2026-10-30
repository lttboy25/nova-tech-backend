package nhom11.nova.exception.product;

import java.util.UUID;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(UUID productId, int currentStock, int requestedQuantity)
    {
        super("Sản phẩm " + productId + " không đủ tồn kho: hiện có " + currentStock
                + ", yêu cầu bán " + requestedQuantity);
    }
}
