package nhom11.nova.dto.order;

import lombok.*;
import nhom11.nova.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
}
