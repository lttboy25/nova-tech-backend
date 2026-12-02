package nhom11.nova.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SummaryResponse {
    private BigDecimal totalRevenue;       // doanh thu kỳ này (không gồm phí ship)
    private long totalOrders;              // số đơn tính doanh thu
    private BigDecimal averageOrderValue;
    private long deliveredOrders;
    private long cancelledOrders;
    private long allOrders;                // mọi trạng thái, dùng cho "x% tổng đơn"

    private BigDecimal previousRevenue;    // kỳ trước, cùng độ dài
    private long previousOrders;
    private Double revenueGrowthPercent;   // null nếu kỳ trước = 0
    private Double orderGrowthPercent;     // null nếu kỳ trước = 0
    private BigDecimal refundedAmount;     // tổng tiền đã hoàn trong kỳ (theo ngày hoàn)
    private long refundedCount;            // số đơn đã hoàn tiền trong kỳ
}