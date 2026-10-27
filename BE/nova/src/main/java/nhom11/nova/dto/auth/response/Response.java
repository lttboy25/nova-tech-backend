package nhom11.nova.dto.auth.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Response<T> {
    private boolean success;
    private int status;
    private String message;
    private T data;
    private Object errors;
    private Instant timestamp = Instant.now();

    public static <T> Response<T> success(String message, T data) {
        return new Response<>(true, 200, message, data, null, Instant.now());
    }

    public static <T> Response<T> error(int status, String message, Object errors) {
        return new Response<>(false, status, message, null, errors, Instant.now());
    }
}
