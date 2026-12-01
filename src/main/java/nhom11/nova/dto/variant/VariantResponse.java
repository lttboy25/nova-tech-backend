package nhom11.nova.dto.variant;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class VariantResponse {
    private UUID variantId;
    private String name;
    private Map<String, String> options;
    private String sku;
    private BigDecimal price;
    private Integer stock;
    private boolean outOfStock;
    private String imageUrl;
    private boolean active;
}
