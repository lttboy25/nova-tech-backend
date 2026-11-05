package nhom11.nova.dto.product;

import nhom11.nova.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * MODULE 6 / 8 / 9 — response chung cho tạo, xem theo brand, sửa sản phẩm.
 * Product entity không có updatedAt, nên response cũng không có.
 */
public record ProductResponse(
        UUID productId,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        ProductStatus status,
        UUID brandId,
        String brandName,
        UUID categoryId,
        String categoryName,
        LocalDateTime createdAt
) {}
