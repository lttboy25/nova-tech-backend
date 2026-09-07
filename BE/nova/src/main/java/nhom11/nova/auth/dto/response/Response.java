package nhom11.nova.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder

public class Response<T> {
    @Builder.Default
    private int code = 1000;

    private String message;
    private T result;

}
