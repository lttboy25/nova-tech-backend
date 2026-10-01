package nhom11.nova.dto.Brand;

import nhom11.nova.enums.BrandStatus;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * MODULE 1 (suy luận lại) — dùng chung cho create/update/activate/deactivate/list.
 */
public record BrandResponse(
        UUID brandId,
        String brandName,
        String description,
        String logo,
        BrandStatus brandStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
