package nhom11.nova.category.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import nhom11.nova.enums.ProductStatus;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ProductInCategoryResponse {
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private LocalDateTime createdAt;
    private ProductStatus status;

    private String brandName;
    private String categoryName;
    private List<String> imageUrls;
}
