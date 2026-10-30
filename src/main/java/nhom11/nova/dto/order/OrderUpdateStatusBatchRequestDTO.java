package nhom11.nova.dto.order;

import lombok.*;
import nhom11.nova.enums.OrderStatus;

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
public class OrderUpdateStatusBatchRequestDTO {
    private List<String> orderIds;
    private OrderStatus newStatus;
}
