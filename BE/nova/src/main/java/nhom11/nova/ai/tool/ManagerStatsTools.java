package nhom11.nova.ai.tool;

import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.service.ProductInteractionService;
import nhom11.nova.dto.response.BestSellerResponse;
import nhom11.nova.dto.response.InventoryStatisticsResponse;
import nhom11.nova.dto.response.OrderStatusStatisticsResponse;
import nhom11.nova.dto.response.RevenueStatisticsResponse;
import nhom11.nova.enums.RevenuePeriod;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.service.StatisticsService;
import nhom11.nova.util.SecurityUtils;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ManagerStatsTools {
    private final StatisticsService stats;
    private final ProductInteractionService hot;

    private void requireManager() {
        if (!SecurityUtils.isManager())
            throw new AppException(ErrorCode.UNAUTHORIZED);
    }

    @Tool(description = "Top sản phẩm bán chạy theo doanh số")
    public List<BestSellerResponse> bestSellers(@ToolParam(description = "Số lượng 1-20") int limit) {
        requireManager();
        return stats.getBestSellers(Math.max(1, Math.min(limit, 20)));
    }
    @Tool(description = "Sản phẩm tồn kho thấp hơn hoặc bằng ngưỡng")
    public List<InventoryStatisticsResponse> lowStock(@ToolParam(description = "Ngưỡng tồn kho") int threshold) {
        requireManager(); return stats.getInventoryStatistics(threshold);
    }
    @Tool(description = "Doanh thu theo kỳ. period theo enum RevenuePeriod (ví dụ MONTH); from/to dạng yyyy-MM-dd, có thể bỏ trống")
    public List<RevenueStatisticsResponse> revenue(String period, String from, String to) {
        requireManager();
        LocalDateTime f = (from == null || from.isBlank()) ? null : LocalDate.parse(from).atStartOfDay();
        LocalDateTime t = (to == null || to.isBlank()) ? null : LocalDate.parse(to).plusDays(1).atStartOfDay();
        return stats.getRevenueStatistics(RevenuePeriod.valueOf(period.toUpperCase()), f, t);
    }
    @Tool(description = "Thống kê đơn hàng theo trạng thái")
    public List<OrderStatusStatisticsResponse> orderStatus() { requireManager(); return stats.getOrderStatusStatistics(); }

    @Tool(description = "Sản phẩm đang hot dựa trên lượt xem, thêm giỏ, đặt hàng trong N ngày gần đây")
    public List<ProductInteractionService.HotProductDto> hotProducts(int days) {
        requireManager(); return hot.topHot(Math.max(1, Math.min(days, 30)), 10);
    }
}
