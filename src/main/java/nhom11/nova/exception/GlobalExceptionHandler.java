package nhom11.nova.exception;

import lombok.extern.slf4j.Slf4j;
import nhom11.nova.dto.auth.response.Response;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Response<Object>> handleAppException(AppException ex) {
        return build(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response<Object>> handleValidation(MethodArgumentNotValidException ex) {
        // Danh sách lỗi theo từng field: "stock: Tồn kho khi tạo sản phẩm tối thiểu là 1"
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + resolveMessage(e.getDefaultMessage()))
                .toList();

        ErrorCode errorCode = ErrorCode.INVALID_KEY;
        String message = errorCode.getMessage();

        FieldError first = ex.getBindingResult().getFieldError();
        if (first != null && first.getDefaultMessage() != null) {
            String raw = first.getDefaultMessage();
            try {
                errorCode = ErrorCode.valueOf(raw);      // message là tên enum (kiểu cũ)
                message = errorCode.getMessage();
            } catch (IllegalArgumentException e) {
                message = raw;                           // message tiếng Việt của annotation -> dùng luôn
            }
        }

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(Response.builder()
                        .status(errorCode.getCode())
                        .message(message)
                        .errors(errors)
                        .build());
    }

    private String resolveMessage(String raw) {
        if (raw == null) return ErrorCode.INVALID_KEY.getMessage();
        try {
            return ErrorCode.valueOf(raw).getMessage();
        } catch (IllegalArgumentException e) {
            return raw;
        }
    }
    // JSON sai định dạng, UUID/enum/số không đúng kiểu trong body -> trả 400 kèm message chi tiết
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Response<Object>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON request: {}", ex.getMessage());

        String message = "Dữ liệu gửi lên không đúng định dạng (sai kiểu dữ liệu số, ngày tháng hoặc cấu trúc JSON)";

        // Nếu bạn muốn lấy chi tiết hơn nguyên nhân do trường nào (nếu parse được từ message của Jackson)
        if (ex.getMessage() != null && ex.getMessage().contains("BigDecimal")) {
            message = "Trường giá tiền (price) phải là kiểu số hợp lệ";
        } else if (ex.getMessage() != null && ex.getMessage().contains("Integer")) {
            message = "Trường tồn kho (stock) phải là số nguyên hợp lệ";
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Response.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message(message)
                        .build());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Response<Object>> handleAccessDenied(AccessDeniedException ex) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) {
            return build(ErrorCode.UNAUTHENTICATED, ErrorCode.UNAUTHENTICATED.getMessage());   // 401
        }
        return build(ErrorCode.UNAUTHORIZED, ErrorCode.UNAUTHORIZED.getMessage());             // 403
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
        if (ex instanceof org.springframework.web.ErrorResponse er) {
            return ResponseEntity.status(er.getStatusCode())
                    .body(Response.builder().status(er.getStatusCode().value()).message(ex.getMessage()).build());
        }
        log.error("Unhandled exception", ex);
        return build(ErrorCode.UNCATEGORIZED_EXCEPTION, ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
    }

//    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
//    public ResponseEntity<Response<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
//        String message = "Tham số '" + ex.getName() + "' không đúng định dạng";
//        return build(ErrorCode.INVALID_KEY, message);
//    }

    private ResponseEntity<Response<Object>> build(ErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.getStatusCode())
                .body(Response.builder()
                        .status(errorCode.getCode())
                        .message(message)
                        .build());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Response<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(ErrorCode.INVALID_KEY, "Giá trị của tham số '" + ex.getName() + "' không hợp lệ");
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<Response<Object>> handleNotFound(
            org.springframework.web.servlet.resource.NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Response.builder().status(404).message("Không tìm thấy đường dẫn").build());
    }

    // Thiếu part "images" trong form-data (case hay gặp nhất)
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Response<Object>> handleMissingPart(MissingServletRequestPartException ex) {
        return build(ErrorCode.INVALID_KEY,
                "Thiếu dữ liệu bắt buộc: '" + ex.getRequestPartName() + "' (vui lòng chọn ít nhất 1 ảnh)");
    }

    // Thiếu @RequestParam
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Response<Object>> handleMissingParam(MissingServletRequestParameterException ex) {
        return build(ErrorCode.INVALID_KEY, "Thiếu tham số bắt buộc: '" + ex.getParameterName() + "'");
    }

    // File vượt giới hạn multipart (ErrorCode có sẵn: IMAGE_TOO_LARGE, HTTP 413)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Response<Object>> handleMaxUpload(MaxUploadSizeExceededException ex) {
        return build(ErrorCode.IMAGE_TOO_LARGE, "Mỗi ảnh tối đa 5MB");
    }

    // Request không phải multipart/form-data (ví dụ gửi JSON vào API upload)
    @ExceptionHandler({MultipartException.class, HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<Response<Object>> handleNotMultipart(Exception ex) {
        return build(ErrorCode.INVALID_KEY, "Yêu cầu phải gửi dạng multipart/form-data kèm trường 'images'");
    }
}
