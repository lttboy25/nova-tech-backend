package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.ShippingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
@Table(name = "shippings")
public class Shipping {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shippingId;

    private String recipientName;

    private String recipientPhone;

    private String shippingAddress;

    private String shippingMethod;

    private BigDecimal shippingFee;

    private String trackingNumber;

    private LocalDateTime estimatedDeliveryDate;

    private LocalDateTime actualDeliveryDate;

    @Enumerated(EnumType.STRING)
    private ShippingStatus status;

    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    private Order order;
}
