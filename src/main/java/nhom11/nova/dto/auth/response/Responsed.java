package nhom11.nova.dto.auth.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder

public class Responsed<T> {
    @Builder.Default
    private int code = 1000;

    private String message;
    private T result;

}
