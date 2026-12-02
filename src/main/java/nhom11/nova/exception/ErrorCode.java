package nhom11.nova.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    // Auth / JWT (10xx)
    UNAUTHENTICATED(1001, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1002, "You do not have permission", HttpStatus.FORBIDDEN),
    INVALID_TOKEN(1003, "Token is invalid or expired", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_REVOKED(1004, "Refresh token has been revoked", HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(1005, "Email or password is incorrect", HttpStatus.UNAUTHORIZED),
    OTP_TOO_SOON(1005, "OTP sent too soon", HttpStatus.TOO_MANY_REQUESTS),
    TOKEN_REQUIRED(1006, "Token is required", HttpStatus.BAD_REQUEST),

    // User (11xx)
    USER_EXISTED(1101, "Your infomation (Email or Phone number) already exists", HttpStatus.CONFLICT),
    USER_NOT_EXISTED(1102, "User not existed", HttpStatus.NOT_FOUND),
    INVALID_PASSWORD(1103, "Password is incorrect", HttpStatus.BAD_REQUEST),
    USER_INACTIVE(1104, "Account has been deactivated", HttpStatus.FORBIDDEN),
    CANNOT_UPDATE_SELF_STATUS(1105, "You cannot change your own account status", HttpStatus.FORBIDDEN),
    USER_HAS_ORDERS(1106, "Tài khoản đã có đơn hàng nên không thể xóa. Hãy khóa tài khoản thay vì xóa", HttpStatus.CONFLICT),
    CANNOT_DELETE_USER(1107, "Không thể xóa tài khoản của chính mình hoặc tài khoản quản lý", HttpStatus.FORBIDDEN),

    // OTP / Email (12xx)
    OTP_INVALID(1201, "OTP is invalid or expired", HttpStatus.BAD_REQUEST),
    OTP_INCORRECT(1202, "OTP is incorrect", HttpStatus.BAD_REQUEST),
    EMAIL_SEND_FAILED(1203, "Failed to send email", HttpStatus.INTERNAL_SERVER_ERROR),
    OTP_BLANK(1204, "Missing otp value", HttpStatus.BAD_REQUEST),

    // Category (13xx)
    CATEGORY_NOT_FOUND(1301, "Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_ALREADY_EXISTS(1302, "Category already exists", HttpStatus.CONFLICT),
    CATEGORY_IN_USE(1303, "Category still has related products", HttpStatus.CONFLICT),
    CATEGORY_INACTIVE(1304, "Category is inactive, cannot add product", HttpStatus.BAD_REQUEST),
    CATEGORY_NAME_ALREADY_EXISTS(1305, "Category name already exists", HttpStatus.CONFLICT),

    // Brand (14xx)
    BRAND_NOT_FOUND(1401, "Brand not found", HttpStatus.NOT_FOUND),
    BRAND_ALREADY_EXISTS(1402, "Brand already exists", HttpStatus.CONFLICT),
    BRAND_IN_USE(1403, "Brand still has related products", HttpStatus.CONFLICT),
    BRAND_STATUS_CONFLICT(1404, "Brand is already in this status", HttpStatus.CONFLICT),
    BRAND_INACTIVE(1405, "Brand is inactive, cannot add product", HttpStatus.BAD_REQUEST),

    // Product / Image (15xx)
    PRODUCT_NOT_FOUND(1501, "Product not found", HttpStatus.NOT_FOUND),
    PRODUCT_ALREADY_EXISTS(1502, "Product already exists", HttpStatus.CONFLICT),
    PRODUCT_DELETED(1503, "Product is not available", HttpStatus.BAD_REQUEST),
    INSUFFICIENT_STOCK(1504, "Quantity exceeds available stock", HttpStatus.BAD_REQUEST),
    INVALID_PRICE_RANGE(1505, "Invalid price range", HttpStatus.BAD_REQUEST),
    IMAGE_NOT_FOUND(1506, "Product image not found", HttpStatus.NOT_FOUND),
    MAX_IMAGE_COUNT_EXCEEDED(1507, "Maximum number of images exceeded", HttpStatus.BAD_REQUEST),
    INVALID_IMAGE_FILE(1508, "Only JPEG, PNG, WEBP images are accepted", HttpStatus.BAD_REQUEST),
    IMAGE_TOO_LARGE(1509, "Image exceeds the 5MB limit", HttpStatus.PAYLOAD_TOO_LARGE),
    IMAGE_UPLOAD_FAILED(1510, "Image upload failed", HttpStatus.INTERNAL_SERVER_ERROR),
    VARIANT_NOT_FOUND(1512, "Không tìm thấy phiên bản sản phẩm", HttpStatus.NOT_FOUND),
    VARIANT_REQUIRED(1513, "Vui lòng chọn phiên bản (màu, dung lượng...) trước khi thêm vào giỏ", HttpStatus.BAD_REQUEST),
    VARIANT_INVALID(1514, "Thông tin biến thể không hợp lệ", HttpStatus.BAD_REQUEST),
    VARIANT_STOCK_MANAGED(1515, "Sản phẩm có biến thể: hãy cập nhật tồn kho từng biến thể trong trang sửa sản phẩm", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_DELETED(1511, "Product is not deleted, nothing to restore", HttpStatus.CONFLICT),

    // Cart (16xx)
    CART_NOT_FOUND(1604, "Cart not found", HttpStatus.NOT_FOUND),
    CART_ITEM_NOT_FOUND(1601, "Cart item not found", HttpStatus.NOT_FOUND),
    INVALID_QUANTITY(1602, "Quantity must be greater than 0", HttpStatus.BAD_REQUEST),
    NO_ITEM_SELECTED(1603, "Please select at least one item", HttpStatus.BAD_REQUEST),

    // Order (17xx)
    ORDER_NOT_FOUND(1701, "Order not found", HttpStatus.NOT_FOUND),
    ORDER_ACCESS_DENIED(1702, "You are not allowed to access this order", HttpStatus.FORBIDDEN),
    ORDER_INVALID_STATE(1703, "Order cannot be updated in its current state", HttpStatus.BAD_REQUEST),

    // Payment (18xx)
    PAYMENT_NOT_FOUND(1801, "Payment not found", HttpStatus.NOT_FOUND),
    PAYMENT_ALREADY_EXISTS(1802, "Order already has a payment", HttpStatus.CONFLICT),
    PAYMENT_ALREADY_PROCESSED(1803, "Payment has already been processed", HttpStatus.CONFLICT),
    PAYMENT_FAILED(1804, "Payment processing failed", HttpStatus.BAD_REQUEST),
    RECEIPT_NOT_FOUND(1805, "Receipt not found for this payment", HttpStatus.NOT_FOUND),
    PAYMENT_ORDER_CANCELLED(1806, "Order has been cancelled, payment is not allowed", HttpStatus.BAD_REQUEST),
    PAYMENT_METHOD_NOT_PROCESSABLE(1807, "Cash payments are confirmed by a manager on delivery, not processed online",
            HttpStatus.BAD_REQUEST),
    PAYMENT_REFUND_FAILED(1808, "Refund failed, the order was not cancelled", HttpStatus.BAD_GATEWAY),

    // Validation (19xx)
    INVALID_KEY(1900, "Invalid input data", HttpStatus.BAD_REQUEST),
    INVALID_SORT_FIELD(1901, "Invalid sort field", HttpStatus.BAD_REQUEST),
    INVALID_PAGE_SIZE(1902, "Page must be >= 0 and size between 1 and 100", HttpStatus.BAD_REQUEST),
    INVALID_DATE_RANGE(1903, "Start date must not be after end date", HttpStatus.BAD_REQUEST),
    INVALID_TEMP(1904, "Invalid price range", HttpStatus.BAD_REQUEST),
    REASON_REQUIRED(1905, "Reason is required", HttpStatus.BAD_REQUEST),
    INVALID_STATUS(1906, "Invalid status value", HttpStatus.BAD_REQUEST),
    NAME_REQUIRED(1907, "Name is required", HttpStatus.BAD_REQUEST),
    NAME_INVALID_LENGTH(1908, "Name must be between 2 and 100 characters", HttpStatus.BAD_REQUEST),
    EMAIL_REQUIRED(1909, "Email is required", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID(1910, "Email is invalid", HttpStatus.BAD_REQUEST),
    EMAIL_TOO_LONG(1911, "Email must not exceed 255 characters", HttpStatus.BAD_REQUEST),
    PHONE_REQUIRED(1912, "Phone is required", HttpStatus.BAD_REQUEST),
    PASSWORD_REQUIRED(1914, "Password is required", HttpStatus.BAD_REQUEST),
    PASSWORD_TOO_SHORT(1915, "Password must be at least 6 characters", HttpStatus.BAD_REQUEST),
    PASSWORD_WEAK(1916, "Password must contain uppercase, lowercase, digit and special character",
            HttpStatus.BAD_REQUEST),
    ROLE_REQUIRED(1917, "Role is required", HttpStatus.BAD_REQUEST),
    IMAGE_URL_INVALID(1925, "Image URL must start with http:// or https://", HttpStatus.BAD_REQUEST),
    FULLNAME_REQUIRED(1928, "Full name is required", HttpStatus.BAD_REQUEST),
    FULLNAME_INVALID_LENGTH(1929, "Full name must be between 2 and 100 characters", HttpStatus.BAD_REQUEST),
    FULLNAME_INVALID(1930, "Full name contains invalid characters", HttpStatus.BAD_REQUEST),
    ADDRESS_TOO_LONG(1931, "Address must not exceed 255 characters", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID_LENGTH(1932, "Password must be between 8 and 64 characters", HttpStatus.BAD_REQUEST),
    OTP_TOO_LONG(1933, "OTP must not exceed 6 characters", HttpStatus.BAD_REQUEST),
    EMAIL_MUST_BE_GMAIL(1934, "Email must end with @gmail.com", HttpStatus.BAD_REQUEST),
    INVALID_IMAGE_URL(1935, "Invalid image url", HttpStatus.BAD_REQUEST),
    PUBLIC_ID_REQUIRED(1936, "Public id is required", HttpStatus.BAD_REQUEST),
    PHONE_INVALID(1937, "Phone number is invalid", HttpStatus.BAD_REQUEST),
    CATEGORY_NAME_INVALID_LENGTH(1938, "Category name must be between 3 and 300 characters", HttpStatus.BAD_REQUEST),
    CATEGORY_NAME_INVALID(1939, "Category name contains invalid characters", HttpStatus.BAD_REQUEST),
    CATEGORY_STATUS_REQUIRED(1940, "Category status is required", HttpStatus.BAD_REQUEST),
    CATEGORY_DESCRIPTION_INVALID_LENGTH(1941, "Category description max 1000 words", HttpStatus.BAD_REQUEST),

    // Shipping (20xx)
    SHIPPING_NOT_FOUND(2001, "Shipping not found", HttpStatus.NOT_FOUND),
    SHIPPING_ALREADY_EXISTS(2002, "Order already has shipping info", HttpStatus.CONFLICT),
    SHIPPING_INVALID_STATE(2003, "Shipping cannot be updated in its current state", HttpStatus.CONFLICT),
    SHIPPING_INVALID_TRANSITION(2004, "Invalid shipping status transition", HttpStatus.BAD_REQUEST),
    SHIPPING_ORDER_CANCELLED(2005, "Order has been cancelled, shipping cannot be updated", HttpStatus.BAD_REQUEST),
    INVALID_DELIVERY_DATE(2006, "Actual delivery date is invalid", HttpStatus.BAD_REQUEST),

    // Audit log (21xx)
    AUDIT_LOG_NOT_FOUND(2101, "Audit log not found", HttpStatus.NOT_FOUND),

    // Fallback
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized exception", HttpStatus.INTERNAL_SERVER_ERROR),

    // AI (22xx)
    AI_DRAFT_NOT_FOUND(2201, "Order draft not found or already processed", HttpStatus.CONFLICT),
    AI_DRAFT_STALE(2202, "Price changed since the draft was prepared, please prepare again", HttpStatus.CONFLICT),
    AI_RATE_LIMITED(2203, "Too many AI requests, please slow down", HttpStatus.TOO_MANY_REQUESTS),

    // Review (23xx)
    REVIEW_NOT_FOUND(2301, "Không tìm thấy đánh giá", HttpStatus.NOT_FOUND),
    REVIEW_ALREADY_EXISTS(2302, "Bạn đã đánh giá sản phẩm này, hãy sửa đánh giá cũ", HttpStatus.CONFLICT),
    REVIEW_NOT_PURCHASED(2303, "Bạn cần mua và nhận sản phẩm này trước khi đánh giá", HttpStatus.FORBIDDEN),
    REVIEW_ACCESS_DENIED(2304, "Bạn không có quyền thao tác với đánh giá này", HttpStatus.FORBIDDEN);

    private final int code;
    private final String message;
    private final HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}
