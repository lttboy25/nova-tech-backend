package nhom11.nova.dto.order;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDetailResponseDTO {
    private UUID orderDetailId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    private UUID productId;
    private String name;
    private UUID variantId;
    private String variantName;   // null nếu sản phẩm không có biến thể
}
