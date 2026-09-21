package nhom11.nova.dto.order;

import lombok.*;
import nhom11.nova.entity.User;
import nhom11.nova.enums.OrderStatus;

import java.time.LocalDate;
import java.util.UUID;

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
public class OrderGetAllRequestDTO {
    private OrderStatus status;
    private UUID userId;
    private LocalDate fromDate;
    private LocalDate toDate;
}
