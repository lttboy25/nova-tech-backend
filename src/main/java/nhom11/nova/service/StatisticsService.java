package nhom11.nova.service;

import nhom11.nova.dto.response.BestSellerResponse;
import nhom11.nova.dto.response.GroupRevenueResponse;
import nhom11.nova.dto.response.InventoryStatisticsResponse;
import nhom11.nova.dto.response.OrderStatusStatisticsResponse;
import nhom11.nova.dto.response.RevenueStatisticsResponse;
import nhom11.nova.enums.RevenuePeriod;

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
