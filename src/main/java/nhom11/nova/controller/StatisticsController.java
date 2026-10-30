package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Responsed;
import nhom11.nova.dto.response.BestSellerResponse;
import nhom11.nova.dto.response.GroupRevenueResponse;
import nhom11.nova.dto.response.InventoryStatisticsResponse;
import nhom11.nova.dto.response.OrderStatusStatisticsResponse;
import nhom11.nova.dto.response.RevenueStatisticsResponse;
import nhom11.nova.enums.RevenuePeriod;
import nhom11.nova.service.StatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

/**
 * nova
 * Author: Vien Thieu
 * Date: 17/09/2026
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/statistics")
@PreAuthorize("hasRole('MANAGER')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    /**
     * 1. Thống kê doanh thu theo ngày/tháng/năm.
     */
    @GetMapping("/revenue")
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<List<RevenueStatisticsResponse>> getRevenueStatistics(
            @RequestParam(defaultValue = "MONTH") RevenuePeriod period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return Responsed.<List<RevenueStatisticsResponse>>builder()
                .result(statisticsService.getRevenueStatistics(period, from, to))
                .build();
    }

    /**
     * 2. Thống kê số lượng đơn hàng theo trạng thái.
     */
    @GetMapping("/orders")
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<List<OrderStatusStatisticsResponse>> getOrderStatusStatistics() {
        return Responsed.<List<OrderStatusStatisticsResponse>>builder()
                .result(statisticsService.getOrderStatusStatistics())
                .build();
    }

    /**
     * 3. Thống kê tồn kho: sản phẩm sắp hết hàng/hết hàng (stock <= threshold).
     */
    @GetMapping("/inventory")
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<List<InventoryStatisticsResponse>> getInventoryStatistics(
            @RequestParam(defaultValue = "10") int threshold) {
        return Responsed.<List<InventoryStatisticsResponse>>builder()
                .result(statisticsService.getInventoryStatistics(threshold))
                .build();
    }

    /**
     * 4. Thống kê sản phẩm bán chạy: top sản phẩm theo số lượng bán.
     */
    @GetMapping("/best-sellers")
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<List<BestSellerResponse>> getBestSellers(
            @RequestParam(defaultValue = "10") int limit) {
        return Responsed.<List<BestSellerResponse>>builder()
                .result(statisticsService.getBestSellers(limit))
                .build();
    }

    /**
     * 5a. Thống kê doanh thu theo danh mục.
     */
    @GetMapping("/category-revenue")
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<List<GroupRevenueResponse>> getRevenueByCategory() {
        return Responsed.<List<GroupRevenueResponse>>builder()
                .result(statisticsService.getRevenueByCategory())
                .build();
    }

    /**
     * 5b. Thống kê doanh thu theo thương hiệu.
     */
    @GetMapping("/brand-revenue")
    @PreAuthorize("hasRole('MANAGER')")
    public Responsed<List<GroupRevenueResponse>> getRevenueByBrand() {
        return Responsed.<List<GroupRevenueResponse>>builder()
                .result(statisticsService.getRevenueByBrand())
                .build();
    }
}
