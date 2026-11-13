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


    // User (11xx)
    USER_EXISTED(1101, "Email already exists", HttpStatus.CONFLICT),
    USER_NOT_EXISTED(1102, "User not existed", HttpStatus.NOT_FOUND),
    INVALID_PASSWORD(1103, "Password is incorrect", HttpStatus.BAD_REQUEST),
    USER_INACTIVE(1104, "Account has been deactivated", HttpStatus.FORBIDDEN),

    // OTP / Email (12xx)
    OTP_INVALID(1201, "OTP is invalid or expired", HttpStatus.BAD_REQUEST),
    OTP_INCORRECT(1202, "OTP is incorrect", HttpStatus.BAD_REQUEST),
    EMAIL_SEND_FAILED(1203, "Failed to send email", HttpStatus.INTERNAL_SERVER_ERROR),

    // Category (13xx)
    CATEGORY_NOT_FOUND(1301, "Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_ALREADY_EXISTS(1302, "Category already exists", HttpStatus.CONFLICT),
    CATEGORY_IN_USE(1303, "Category still has related products", HttpStatus.CONFLICT),

    // Brand (14xx)
    BRAND_NOT_FOUND(1401, "Brand not found", HttpStatus.NOT_FOUND),
    BRAND_ALREADY_EXISTS(1402, "Brand already exists", HttpStatus.CONFLICT),
    BRAND_IN_USE(1403, "Brand still has related products", HttpStatus.CONFLICT),
    BRAND_STATUS_CONFLICT(1404, "Brand is already in this status", HttpStatus.CONFLICT),

    // Product / Image (15xx)
    PRODUCT_NOT_FOUND(1501, "Product not found", HttpStatus.NOT_FOUND),
    PRODUCT_ALREADY_EXISTS(1502, "Product already exists", HttpStatus.CONFLICT),
    PRODUCT_DELETED(1503, "Product has been deleted", HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK(1504, "Quantity exceeds available stock", HttpStatus.CONFLICT),
    INVALID_PRICE_RANGE(1505, "Invalid price range", HttpStatus.BAD_REQUEST),
    IMAGE_NOT_FOUND(1506, "Product image not found", HttpStatus.NOT_FOUND),
    MAX_IMAGE_COUNT_EXCEEDED(1507, "Maximum number of images exceeded", HttpStatus.BAD_REQUEST),
    INVALID_IMAGE_FILE(1508, "Only JPEG, PNG, WEBP images are accepted", HttpStatus.BAD_REQUEST),
    IMAGE_TOO_LARGE(1509, "Image exceeds the 5MB limit", HttpStatus.PAYLOAD_TOO_LARGE),
    IMAGE_UPLOAD_FAILED(1510, "Image upload failed", HttpStatus.INTERNAL_SERVER_ERROR),

    // Cart (16xx)
    CART_NOT_FOUND(1604, "Cart not found", HttpStatus.NOT_FOUND),
    CART_ITEM_NOT_FOUND(1601, "Cart item not found", HttpStatus.NOT_FOUND),
    INVALID_QUANTITY(1602, "Quantity must be greater than 0", HttpStatus.BAD_REQUEST),
    NO_ITEM_SELECTED(1603, "Please select at least one item", HttpStatus.BAD_REQUEST),

    // Order (17xx)
    ORDER_NOT_FOUND(1701, "Order not found", HttpStatus.NOT_FOUND),
    ORDER_ACCESS_DENIED(1702, "You are not allowed to access this order", HttpStatus.FORBIDDEN),
    ORDER_INVALID_STATE(1703, "Order cannot be updated in its current state", HttpStatus.CONFLICT),

    // Payment (18xx)
    PAYMENT_NOT_FOUND(1801, "Payment not found", HttpStatus.NOT_FOUND),
    PAYMENT_ALREADY_EXISTS(1802, "Order already has a payment", HttpStatus.CONFLICT),
    PAYMENT_ALREADY_PROCESSED(1803, "Payment has already been processed", HttpStatus.CONFLICT),
    PAYMENT_FAILED(1804, "Payment processing failed", HttpStatus.BAD_REQUEST),
    RECEIPT_NOT_FOUND(1805, "Receipt not found for this payment", HttpStatus.NOT_FOUND),

    // Validation (19xx)
    INVALID_KEY(1900, "Invalid input data", HttpStatus.BAD_REQUEST),
    INVALID_SORT_FIELD(1901, "Invalid sort field", HttpStatus.BAD_REQUEST),
    INVALID_PAGE_SIZE(1902, "Page size must be at least 1", HttpStatus.BAD_REQUEST),
    INVALID_DATE_RANGE(1903, "Start date must not be after end date", HttpStatus.BAD_REQUEST),

    // Shipping (20xx)
    SHIPPING_NOT_FOUND(2001, "Shipping not found", HttpStatus.NOT_FOUND),
    SHIPPING_ALREADY_EXISTS(2002, "Order already has shipping info", HttpStatus.CONFLICT),
    SHIPPING_INVALID_STATE(2003, "Shipping cannot be updated in its current state", HttpStatus.CONFLICT),
    INVALID_TEMP(2004, "Invalid price range", HttpStatus.BAD_REQUEST),
    REASON_REQUIRED(2005, "Reason is required", HttpStatus.BAD_REQUEST),
    INVALID_STATUS(2006, "Invalid status value", HttpStatus.BAD_REQUEST),
    NAME_REQUIRED(2007, "Name is required", HttpStatus.BAD_REQUEST),
    NAME_INVALID_LENGTH(2008, "Name must be between 2 and 100 characters", HttpStatus.BAD_REQUEST),
    EMAIL_REQUIRED(2009, "Email is required", HttpStatus.BAD_REQUEST),
    EMAIL_INVALID(2010, "Email is invalid", HttpStatus.BAD_REQUEST),
    EMAIL_TOO_LONG(2011, "Email must not exceed 255 characters", HttpStatus.BAD_REQUEST),
    PHONE_REQUIRED(2012, "Phone is required", HttpStatus.BAD_REQUEST),
    PHONE_INVALID(2013, "Phone must have 10 digits and start with 0", HttpStatus.BAD_REQUEST),
    PASSWORD_REQUIRED(2014, "Password is required", HttpStatus.BAD_REQUEST),
    PASSWORD_TOO_SHORT(2015, "Password must be at least 6 characters", HttpStatus.BAD_REQUEST),
    PASSWORD_WEAK(2016, "Password must contain at least one letter and one special character", HttpStatus.BAD_REQUEST),
    ROLE_REQUIRED(2017, "Role is required", HttpStatus.BAD_REQUEST),
    DL_NUMBER_REQUIRED(2018, "Driver license number is required", HttpStatus.BAD_REQUEST),
    DL_NUMBER_INVALID(2019, "Driver license number must be 8 to 20 letters or digits", HttpStatus.BAD_REQUEST),
    EXPIRATION_DATE_REQUIRED(2020, "Expiration date is required", HttpStatus.BAD_REQUEST),
    EXPIRATION_DATE_PAST(2021, "Expiration date must be in the future", HttpStatus.BAD_REQUEST),
    SELFIE_REQUIRED(2022, "Selfie image is required", HttpStatus.BAD_REQUEST),
    FRONT_IMG_REQUIRED(2023, "Front image is required", HttpStatus.BAD_REQUEST),
    BACK_IMG_REQUIRED(2024, "Back image is required", HttpStatus.BAD_REQUEST),
    IMAGE_URL_INVALID(2025, "Image URL must start with http:// or https://", HttpStatus.BAD_REQUEST),
    ID_NUMBER_REQUIRED(2026, "ID number is required", HttpStatus.BAD_REQUEST),
    ID_NUMBER_INVALID(2027, "ID number must have 9 or 12 digits", HttpStatus.BAD_REQUEST),

    // Audit log (21xx)
    AUDIT_LOG_NOT_FOUND(2101, "Audit log not found", HttpStatus.NOT_FOUND),

    // Fallback
    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized exception", HttpStatus.INTERNAL_SERVER_ERROR),

    // AI (22xx)
    AI_DRAFT_NOT_FOUND(2201, "Order draft not found or already processed", HttpStatus.CONFLICT),
    AI_DRAFT_STALE(2202, "Price changed since the draft was prepared, please prepare again", HttpStatus.CONFLICT),
    AI_RATE_LIMITED(2203, "Too many AI requests, please slow down", HttpStatus.TOO_MANY_REQUESTS);

    private final int code;
    private final String message;
    private final HttpStatus statusCode;

    ErrorCode(int code, String message, HttpStatus statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }
}