package nhom11.nova.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRevenueResponse {
    private UUID userId;
    private String fullName;
    private String email;
    private long totalOrders;
    private BigDecimal totalSpent;
    private LocalDateTime lastOrderDate;
}