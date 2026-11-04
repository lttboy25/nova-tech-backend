package nhom11.nova.tracking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrackingEventRequest(
        @NotBlank String type,
        @Size(max = 64) String visitorId,
        @Size(max = 64) String productId,
        @Size(max = 200) String query) {}
