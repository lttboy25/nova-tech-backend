package nhom11.nova.dto.cart;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponseDTO {
    private UUID cartItemId;
    private UUID productId;
    private UUID variantId;      // null nếu sản phẩm không có biến thể
    private String variantName;  // vd "Đen / 32GB"
    private Integer stock;       // tồn kho còn lại của dòng này (biến thể hoặc sản phẩm)
    private String name;
    private String imageUrl;;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
