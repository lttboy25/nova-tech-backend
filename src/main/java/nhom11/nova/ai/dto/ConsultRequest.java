package nhom11.nova.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ConsultRequest(@NotBlank String message, @Size(max = 64) String conversationId) {}

