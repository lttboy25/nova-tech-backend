package nhom11.nova.exception.product;

/**
 * MODULE 6 / 9 — ném khi trùng tên sản phẩm trong cùng một brand.
 */
public class ProductAlreadyExistsException extends RuntimeException {
    public ProductAlreadyExistsException(String productName) {
        super("Sản phẩm '" + productName + "' đã tồn tại trong thương hiệu này");
    }
}
