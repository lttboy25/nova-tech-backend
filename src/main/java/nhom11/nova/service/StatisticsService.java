package nhom11.nova.service;

import nhom11.nova.dto.response.*;
import nhom11.nova.enums.RevenuePeriod;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface StatisticsService {

    List<RevenueStatisticsResponse> getRevenueStatistics(RevenuePeriod period, LocalDateTime from, LocalDateTime to);
    List<InventoryStatisticsResponse> getInventoryStatistics(int threshold);

    List<OrderStatusStatisticsResponse> getOrderStatusStatistics(LocalDate from, LocalDate to);
    List<BestSellerResponse> getBestSellers(int limit, LocalDate from, LocalDate to);
    List<GroupRevenueResponse> getRevenueByCategory(LocalDate from, LocalDate to);
    List<GroupRevenueResponse> getRevenueByBrand(LocalDate from, LocalDate to);

    SummaryResponse getSummary(LocalDate from, LocalDate to);
    Page<CustomerRevenueResponse> getRevenueByCustomer(LocalDate from, LocalDate to, int page, int size);
}
