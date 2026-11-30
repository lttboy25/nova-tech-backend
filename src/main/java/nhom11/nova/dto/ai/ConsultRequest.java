package nhom11.nova.dto.ai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ConsultRequest(
        @NotBlank @Size(max = 500) String message,
        @Size(max = 64) @Pattern(regexp = "^[A-Za-z0-9-]*$") String conversationId) {}
