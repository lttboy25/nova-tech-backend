package nhom11.nova.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConsultRequest(
        @NotBlank @Size(max = 2000, message = "Câu hỏi tối đa 2000 ký tự") String message,
        @Size(max = 64) String conversationId) {}

