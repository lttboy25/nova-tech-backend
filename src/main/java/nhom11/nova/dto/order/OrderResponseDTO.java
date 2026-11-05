package nhom11.nova.dto.order;

import lombok.*;
import nhom11.nova.entity.OrderDetail;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.enums.ShippingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
public class OrderResponseDTO {
    private String orderId;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private OrderStatus status;

    private UUID paymentId;
    private PaymentMethod paymentMethod;

    private UUID userId;
    private String phone;

    private UUID shippingId;
    private String recipientName;

    private String customerName;
    private String customerEmail;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentDate;
    private String recipientPhone;
    private String shippingAddress;
    private String shippingMethod;
    private BigDecimal shippingFee;
    private String trackingNumber;
    private LocalDateTime estimatedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    private ShippingStatus shippingStatus;
    private List<OrderDetailResponseDTO> orderDetails;
}
