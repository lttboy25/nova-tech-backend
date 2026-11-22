package nhom11.nova.exception;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.auth.response.Response;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Response<Object>> handleAppException(AppException ex) {
        return build(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response<Object>> handleValidation(MethodArgumentNotValidException ex) {
        ErrorCode errorCode = ErrorCode.INVALID_KEY;
        // getFieldError() có thể null (lỗi cấp class) nên phải kiểm tra
        if (ex.getFieldError() != null && ex.getFieldError().getDefaultMessage() != null) {
            try {
                errorCode = ErrorCode.valueOf(ex.getFieldError().getDefaultMessage());
            } catch (IllegalArgumentException ignored) {
                // message không trùng tên ErrorCode -> dùng INVALID_KEY
            }
        }
        return build(errorCode, errorCode.getMessage());
    }

    // JSON sai định dạng, UUID/enum không hợp lệ trong body/path/param -> 400 thay vì 500
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            ServletRequestBindingException.class,
            IllegalArgumentException.class,
            ArithmeticException.class
    })
    public ResponseEntity<Response<Object>> handleBadInput(Exception ex) {
        log.warn("Bad input: {}", ex.getMessage());
        return build(ErrorCode.INVALID_KEY, ErrorCode.INVALID_KEY.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Response<Object>> handleAccessDenied(AccessDeniedException ex) {
        return build(ErrorCode.UNAUTHORIZED, ErrorCode.UNAUTHORIZED.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Response<Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.error("DB constraint violation", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Response.builder()
                        .status(HttpStatus.CONFLICT.value())
                        .message("Dữ liệu vi phạm ràng buộc hệ thống")
                        .build());
    }

    // Các service đang ném RuntimeException kèm câu báo lỗi tiếng Việt -> trả 400 để FE hiện đúng câu đó
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Response<Object>> handleRuntime(RuntimeException ex) {
        if (ex.getClass() != RuntimeException.class) {
            return handleUncategorized(ex);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Response.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message(ex.getMessage())
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<Object>> handleUncategorized(Exception ex) {
        log.error("Unhandled exception", ex);
        return build(ErrorCode.UNCATEGORIZED_EXCEPTION, ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
    }

    private ResponseEntity<Response<Object>> build(ErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.getStatusCode())
                .body(Response.builder()
                        .status(errorCode.getCode())
                        .message(message)
                        .build());
    }
}
