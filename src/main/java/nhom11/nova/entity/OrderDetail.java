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
@Table(name = "order_details")
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID orderDetailId;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal subtotal;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    // Biến thể đã mua (null nếu sản phẩm không có biến thể)
    @ManyToOne
    @JoinColumn(name = "variant_id")
    private ProductVariant variant;

    // Chụp lại tên biến thể lúc đặt ("Đen / 32GB") để đơn cũ vẫn đúng khi Manager đổi tên biến thể
    @Column(name = "variant_name", length = 150)
    private String variantName;

    public BigDecimal calculateSubtotal() {
        this.subtotal = unitPrice.multiply(
                BigDecimal.valueOf(quantity)
        );
        return this.subtotal;
    }
}
