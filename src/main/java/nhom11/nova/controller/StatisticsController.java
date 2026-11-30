package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.response.*;
import nhom11.nova.enums.RevenuePeriod;
import nhom11.nova.service.StatisticsService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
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

    @GetMapping("/orders")
    public Response<List<OrderStatusStatisticsResponse>> getOrderStatusStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success("Thống kê đơn hàng theo trạng thái thành công",
                statisticsService.getOrderStatusStatistics(from, to));
    }

    @GetMapping("/best-sellers")
    public Response<List<BestSellerResponse>> getBestSellers(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success("Thống kê sản phẩm bán chạy thành công",
                statisticsService.getBestSellers(limit, from, to));
    }

    @GetMapping("/category-revenue")
    public Response<List<GroupRevenueResponse>> getRevenueByCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success("Thống kê doanh thu theo danh mục thành công",
                statisticsService.getRevenueByCategory(from, to));
    }

    @GetMapping("/brand-revenue")
    public Response<List<GroupRevenueResponse>> getRevenueByBrand(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success("Thống kê doanh thu theo thương hiệu thành công",
                statisticsService.getRevenueByBrand(from, to));
    }

    /** KPI + so sánh kỳ trước. Mặc định 7 ngày gần nhất. */
    @GetMapping("/summary")
    public Response<SummaryResponse> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return Response.success("Thống kê tổng quan thành công", statisticsService.getSummary(from, to));
    }

    /** Doanh thu theo khách hàng, sắp xếp theo tổng chi tiêu giảm dần. */
    @GetMapping("/customer-revenue")
    public Response<Page<CustomerRevenueResponse>> getRevenueByCustomer(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.success("Thống kê doanh thu theo khách hàng thành công",
                statisticsService.getRevenueByCustomer(from, to, page, size));
    }

    /** Doanh thu theo DAY / MONTH / YEAR. from/to là LocalDateTime (FE gửi isoLocal). */
    @GetMapping("/revenue")
    public Response<List<RevenueStatisticsResponse>> getRevenueStatistics(
            @RequestParam(defaultValue = "MONTH") RevenuePeriod period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return Response.success("Thống kê doanh thu thành công",
                statisticsService.getRevenueStatistics(period, from, to));
    }

    /** Sản phẩm sắp hết hàng. */
    @GetMapping("/inventory")
    public Response<List<InventoryStatisticsResponse>> getInventoryStatistics(
            @RequestParam(defaultValue = "10") int threshold) {
        return Response.success("Thống kê tồn kho thành công",
                statisticsService.getInventoryStatistics(threshold));
    }
}
