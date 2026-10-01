package nhom11.nova.exception;

import nhom11.nova.exception.brand.BrandAlreadyExistsException;
import nhom11.nova.exception.brand.BrandInUseException;
import nhom11.nova.exception.brand.BrandNotFoundException;
import nhom11.nova.exception.brand.BrandStatusConflictException;
import nhom11.nova.exception.category.CategoryNotFoundException;
import nhom11.nova.exception.product.*;
import jakarta.validation.ConstraintViolationException;
import nhom11.nova.exception.productImage.ImageUploadFailedException;
import nhom11.nova.exception.productImage.MaxImageCountExceededException;
import nhom11.nova.exception.productImage.ProductImageNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * QUAN TRỌNG: file này chắc chắn có phần đóng góp của đồng đội (họ cũng có
 * exception riêng cho module category/audit log...). Bản này CHỈ chứa các
 * handler của Thuận qua module 1-9. Trước khi dùng, gộp thêm các
 * @ExceptionHandler khác mà đồng đội đã viết, tránh trùng @ExceptionHandler
 * cho cùng một loại exception (Spring sẽ lỗi khi khởi động nếu trùng).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ===== MODULE 1 =====
    @ExceptionHandler(BrandAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleBrandAlreadyExists(BrandAlreadyExistsException ex) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    // ===== MODULE 2 =====
    @ExceptionHandler(BrandNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleBrandNotFound(BrandNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(RuntimeException ex) {
        return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    // ===== MODULE 3/4 =====
    @ExceptionHandler(BrandStatusConflictException.class)
    public ResponseEntity<Map<String, Object>> handleBrandStatusConflict(BrandStatusConflictException ex) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    // ===== MODULE 5 — tham số sai kiểu (page/sortBy/status không hợp lệ) =====
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Tham số '" + ex.getName() + "' không hợp lệ: " + ex.getValue();
        return build(HttpStatus.BAD_REQUEST, "Bad Request", message);
    }

    // ===== MODULE 6 =====
    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleCategoryNotFound(CategoryNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler(ProductAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleProductExists(ProductAlreadyExistsException ex) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleBodyValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, "Bad Request", message);
    }

    @ExceptionHandler(BrandInUseException.class)
    public ResponseEntity<Map<String, Object>> handleBrandInUse(BrandInUseException ex) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleProductNotFound(ProductNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler(ProductDeletedException.class)
    public ResponseEntity<?> handleProductDeleted(ProductDeletedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<?> handleInsufficientStock(InsufficientStockException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(InvalidPriceRangeException.class)
    public ResponseEntity<?> handleInvalidPriceRange(InvalidPriceRangeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage()); // 400
    }

    @ExceptionHandler(ImageUploadFailedException.class)
    public ResponseEntity<?> handleImageUploadFailed(ImageUploadFailedException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage()); // 500
    }

    @ExceptionHandler(MaxImageCountExceededException.class)
    public ResponseEntity<?> handleMaxImageExceeded(MaxImageCountExceededException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage()); // 409
    }

    @ExceptionHandler(ProductImageNotFoundException.class)
    public ResponseEntity<?> handleProductImageNotFound(ProductImageNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage()); // 404
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
