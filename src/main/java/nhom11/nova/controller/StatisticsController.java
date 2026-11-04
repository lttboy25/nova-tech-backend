package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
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
    public Response<List<RevenueStatisticsResponse>> getRevenueStatistics(
            @RequestParam(defaultValue = "MONTH") RevenuePeriod period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        List<RevenueStatisticsResponse> result = statisticsService.getRevenueStatistics(period, from, to);
        return Response.success("Thống kê doanh thu thành công", result);
    }

    /**
     * 2. Thống kê số lượng đơn hàng theo trạng thái.
     */
    @GetMapping("/orders")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<List<OrderStatusStatisticsResponse>> getOrderStatusStatistics() {
        List<OrderStatusStatisticsResponse> result = statisticsService.getOrderStatusStatistics();
        return Response.success("Thống kê đơn hàng theo trạng thái thành công", result);
    }

    /**
     * 3. Thống kê tồn kho: sản phẩm sắp hết hàng/hết hàng (stock <= threshold).
     */
    @GetMapping("/inventory")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<List<InventoryStatisticsResponse>> getInventoryStatistics(
            @RequestParam(defaultValue = "10") int threshold) {
        List<InventoryStatisticsResponse> result = statisticsService.getInventoryStatistics(threshold);
        return Response.success("Thống kê tồn kho thành công", result);
    }

    /**
     * 4. Thống kê sản phẩm bán chạy: top sản phẩm theo số lượng bán.
     */
    @GetMapping("/best-sellers")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<List<BestSellerResponse>> getBestSellers(
            @RequestParam(defaultValue = "10") int limit) {
        List<BestSellerResponse> result = statisticsService.getBestSellers(limit);
        return Response.success("Thống kê sản phẩm bán chạy thành công", result);
    }

    /**
     * 5a. Thống kê doanh thu theo danh mục.
     */
    @GetMapping("/category-revenue")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<List<GroupRevenueResponse>> getRevenueByCategory() {
        List<GroupRevenueResponse> result = statisticsService.getRevenueByCategory();
        return Response.success("Thống kê doanh thu theo danh mục thành công", result);
    }

    /**
     * 5b. Thống kê doanh thu theo thương hiệu.
     */
    @GetMapping("/brand-revenue")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<List<GroupRevenueResponse>> getRevenueByBrand() {
        List<GroupRevenueResponse> result = statisticsService.getRevenueByBrand();
        return Response.success("Thống kê doanh thu theo thương hiệu thành công", result);
    }
}
