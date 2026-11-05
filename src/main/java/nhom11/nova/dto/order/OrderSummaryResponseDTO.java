package nhom11.nova.dto.order;

import lombok.*;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 21/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderSummaryResponseDTO {
    private String orderId;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Integer itemCount;
    private String customerName;
    private String customerEmail;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private List<OrderDetailResponseDTO> orderDetails;
}
