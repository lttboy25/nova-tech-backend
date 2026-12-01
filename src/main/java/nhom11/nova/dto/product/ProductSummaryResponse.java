/*
 * @ (#) ProductSummaryResponse.java       1.0
 *
 * Copyright (c) 2026 IUH. All rights reserved
 */
package nhom11.nova.dto.product;


import lombok.Builder;
import lombok.Getter;
import nhom11.nova.enums.ProductStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/*
 * @description:
 * @author: Duc Thuan
 * @date: 27/9/2026
 * @version:    1.0
 * @created:
 */
@Getter
@Builder
public class ProductSummaryResponse {
    private UUID productId;
    private String name;
    private BigDecimal price;
    private Integer stock;
    private boolean outOfStockNow;
    private ProductStatus status;
    private String brandName;
    private String categoryName;
    private String primaryImageUrl;
    private boolean hasVariants;   // true: khách phải vào trang chi tiết chọn biến thể; price là giá thấp nhất
    private LocalDateTime createdAt;
}
