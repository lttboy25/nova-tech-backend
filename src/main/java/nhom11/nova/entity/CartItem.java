package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "cart_items")
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID cartItemId;

    private Integer quantity;

    private BigDecimal unitPrice;

    @ManyToOne
    @JoinColumn(name = "cart_id")
    private Cart cart;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // Biến thể khách đã chọn (null nếu sản phẩm không có biến thể)
    @ManyToOne
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    /** Tồn kho áp dụng cho dòng này: của biến thể nếu có, không thì của sản phẩm */
    public int availableStock() {
        Integer s = variant != null ? variant.getStock() : product.getStock();
        return s == null ? 0 : s;
    }

    public void increaseQuantity() {
        if(availableStock() >= quantity+1)
            this.quantity++;
    }

    public void decreaseQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
        }
    }

    public BigDecimal calculateSubtotal() {
        return unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        );
    }
}
