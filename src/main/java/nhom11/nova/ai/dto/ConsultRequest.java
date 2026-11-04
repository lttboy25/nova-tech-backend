package nhom11.nova.ai.dto;

import jakarta.validation.constraints.NotBlank;

public record ConsultRequest(@NotBlank String message, String conversationId) {}

