package nhom11.nova.thieu.service;

import nhom11.nova.thieu.dto.response.BestSellerResponse;
import nhom11.nova.thieu.dto.response.GroupRevenueResponse;
import nhom11.nova.thieu.dto.response.InventoryStatisticsResponse;
import nhom11.nova.thieu.dto.response.OrderStatusStatisticsResponse;
import nhom11.nova.thieu.dto.response.RevenueStatisticsResponse;
import nhom11.nova.thieu.enums.RevenuePeriod;

import java.time.LocalDateTime;
import java.util.List;

public interface StatisticsService {

    List<RevenueStatisticsResponse> getRevenueStatistics(RevenuePeriod period, LocalDateTime from, LocalDateTime to);

    List<OrderStatusStatisticsResponse> getOrderStatusStatistics();

    List<InventoryStatisticsResponse> getInventoryStatistics(int threshold);

    List<BestSellerResponse> getBestSellers(int limit);

    List<GroupRevenueResponse> getRevenueByCategory();

    List<GroupRevenueResponse> getRevenueByBrand();
}
