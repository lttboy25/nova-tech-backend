package nhom11.nova.tracking.dto;

import jakarta.validation.constraints.*;

public record TrackingEventRequest(
        @NotBlank @Size(max = 30) String type,
        @Pattern(regexp = "^[0-9a-fA-F-]{36}$") String visitorId,
        @Size(max = 64) String productId,
        @Size(max = 200) String query,
        @Min(0) @Max(100000) Integer resultCount,
        @Size(max = 20) String source) {}