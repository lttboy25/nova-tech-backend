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
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ===================== Lỗi nghiệp vụ =====================

    @ExceptionHandler(AppException.class)
    public ResponseEntity<Response<Object>> handleAppException(AppException ex) {
        return build(ex.getErrorCode(), ex.getMessage());
    }

    // ===================== Validation (@Valid) =====================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response<Object>> handleValidation(MethodArgumentNotValidException ex) {
        // Danh sách lỗi theo từng field: "categoryName: Tên danh mục không hợp lệ"
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + resolveMessage(e.getDefaultMessage()))
                .toList();

        ErrorCode errorCode = ErrorCode.INVALID_KEY;
        String message = errorCode.getMessage();

        FieldError first = ex.getBindingResult().getFieldError();
        if (first != null && first.getDefaultMessage() != null) {
            String raw = first.getDefaultMessage();
            try {
                errorCode = ErrorCode.valueOf(raw); // message là tên enum ErrorCode
                message = errorCode.getMessage();
            } catch (IllegalArgumentException e) {
                message = raw; // message tiếng Việt viết thẳng trong annotation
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
        if (raw == null)
            return ErrorCode.INVALID_KEY.getMessage();
        try {
            return ErrorCode.valueOf(raw).getMessage();
        } catch (IllegalArgumentException e) {
            return raw;
        }
    }

    // ===================== Dữ liệu đầu vào sai =====================

    // JSON sai cấu trúc, sai kiểu số/ngày/enum trong body -> 400 kèm message chi
    // tiết
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Response<Object>> handleNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON request: {}", ex.getMessage());

        String message = "Dữ liệu gửi lên không đúng định dạng (sai kiểu dữ liệu, ngày tháng hoặc cấu trúc JSON)";
        String raw = ex.getMessage();
        if (raw != null && raw.contains("BigDecimal")) {
            message = "Trường giá tiền (price) phải là kiểu số hợp lệ";
        } else if (raw != null && raw.contains("Integer")) {
            message = "Trường tồn kho (stock) phải là số nguyên hợp lệ";
        }
        return build(ErrorCode.INVALID_KEY, message);
    }

    // UUID/enum sai ở path hoặc query param
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Response<Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return build(ErrorCode.INVALID_KEY, "Giá trị của tham số '" + ex.getName() + "' không hợp lệ");
    }

    // Thiếu @RequestParam (đồng thời bao luôn ServletRequestBindingException cha
    // nếu muốn thêm vào)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Response<Object>> handleMissingParam(MissingServletRequestParameterException ex) {
        return build(ErrorCode.INVALID_KEY, "Thiếu tham số bắt buộc: '" + ex.getParameterName() + "'");
    }

    // Các lỗi đầu vào chung khác -> 400 thay vì 500
    @ExceptionHandler({ IllegalArgumentException.class, ArithmeticException.class })
    public ResponseEntity<Response<Object>> handleBadInput(Exception ex) {
        log.warn("Bad input: {}", ex.getMessage());
        return build(ErrorCode.INVALID_KEY, ErrorCode.INVALID_KEY.getMessage());
    }

    // ===================== Upload file =====================

    // Thiếu part "images" trong form-data
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<Response<Object>> handleMissingPart(MissingServletRequestPartException ex) {
        return build(ErrorCode.INVALID_KEY,
                "Thiếu dữ liệu bắt buộc: '" + ex.getRequestPartName() + "' (vui lòng chọn ít nhất 1 ảnh)");
    }

    // File vượt giới hạn multipart
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Response<Object>> handleMaxUpload(MaxUploadSizeExceededException ex) {
        return build(ErrorCode.IMAGE_TOO_LARGE, "Mỗi ảnh tối đa 5MB");
    }

    // Request không phải multipart/form-data (gửi JSON vào API upload)
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<Response<Object>> handleNotMultipart(MultipartException ex) {
        return build(ErrorCode.INVALID_KEY, "Yêu cầu phải gửi dạng multipart/form-data kèm trường 'images'");
    }

    // Sai Content-Type (ví dụ gửi form vào API nhận JSON) -> 415 giữ đúng mã của
    // Spring
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Response<Object>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(Response.builder()
                        .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value())
                        .message("Content-Type không được hỗ trợ")
                        .build());
    }

    // ===================== Phân quyền =====================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Response<Object>> handleAccessDenied(AccessDeniedException ex) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) {
            return build(ErrorCode.UNAUTHENTICATED, ErrorCode.UNAUTHENTICATED.getMessage()); // 401
        }
        return build(ErrorCode.UNAUTHORIZED, ErrorCode.UNAUTHORIZED.getMessage()); // 403
    }

    // ===================== Database =====================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Response<Object>> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.error("DB constraint violation", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Response.builder()
                        .status(HttpStatus.CONFLICT.value())
                        .message("Dữ liệu vi phạm ràng buộc hệ thống")
                        .build());
    }

    // ===================== Không tìm thấy đường dẫn =====================

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Response<Object>> handleNotFound(NoResourceFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Response.builder().status(404).message("Không tìm thấy đường dẫn").build());
    }

    // ===================== Lỗi chưa phân loại =====================

    // Service ném RuntimeException "trần" kèm câu tiếng Việt -> 400 để FE hiện đúng
    // câu đó
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Response<Object>> handleRuntime(RuntimeException ex) {
        if (ex.getClass() != RuntimeException.class) {
            return handleUncategorized(ex); // các subclass khác (NPE, ClassCast...) là lỗi thật
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Response.builder()
                        .status(HttpStatus.BAD_REQUEST.value())
                        .message(ex.getMessage())
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response<Object>> handleUncategorized(Exception ex) {
        // Các exception chuẩn của Spring MVC (405, 406...) tự mang sẵn status code
        if (ex instanceof ErrorResponse er) {
            return ResponseEntity.status(er.getStatusCode())
                    .body(Response.builder()
                            .status(er.getStatusCode().value())
                            .message(ex.getMessage())
                            .build());
        }
        log.error("Unhandled exception", ex);
        return build(ErrorCode.UNCATEGORIZED_EXCEPTION, ErrorCode.UNCATEGORIZED_EXCEPTION.getMessage());
    }

    // ===================== Helper =====================

    private ResponseEntity<Response<Object>> build(ErrorCode errorCode, String message) {
        return ResponseEntity.status(errorCode.getStatusCode())
                .body(Response.builder()
                        .status(errorCode.getCode())
                        .message(message)
                        .build());
    }
}