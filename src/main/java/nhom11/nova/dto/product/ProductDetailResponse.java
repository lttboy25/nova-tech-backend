/*
 * @ (#) ProductDetailResponse.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.dto.product;


import lombok.Builder;
import lombok.Getter;
import nhom11.nova.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import nhom11.nova.dto.variant.VariantResponse;
import java.util.UUID;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */
@Builder
@Getter
public class ProductDetailResponse {
    private UUID productId;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private boolean outOfStockNow;      // derived, không lưu DB — stock == 0
    private ProductStatus status;
    private BrandSummaryResponse brand;
    private CategorySummaryResponse category;
    private List<ProductImageResponse> images;
    private Map<String, String> specifications;
    private Double averageRating;   // điểm đánh giá trung bình (1 chữ số thập phân), null nếu chưa có
    private long reviewCount;       // tổng số đánh giá
    private List<VariantResponse> variants;   // rỗng nếu sản phẩm không có biến thể   // thông số kỹ thuật, rỗng nếu chưa có
    private LocalDateTime createdAt;
}
