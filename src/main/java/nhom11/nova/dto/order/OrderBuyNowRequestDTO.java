package nhom11.nova.dto.order;

import lombok.*;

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
public class OrderBuyNowRequestDTO {
    private UUID productId;
    private Integer quantity;
    private UUID variantId;   // bắt buộc nếu sản phẩm có biến thể
}
