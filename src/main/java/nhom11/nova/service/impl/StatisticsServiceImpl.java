package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.response.*;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.OrderDetail;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.repository.PaymentRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.enums.RevenuePeriod;
import nhom11.nova.repository.OrderDetailRepository;
import nhom11.nova.service.StatisticsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private record DateRange(LocalDateTime start, LocalDateTime endExclusive) {}


    /**
     * Đơn được tính doanh thu (dùng chung cho mọi API thống kê doanh thu/bán chạy):
     * không bị hủy VÀ (đã giao hoặc đã thanh toán thành công).
     * Phải khớp với điều kiện WHERE trong OrderDetailRepository.
     */
    static boolean isRevenueOrder(Order order) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return false;
        }
        return order.getStatus() == OrderStatus.DELIVERED
                || (order.getPayment() != null && order.getPayment().getStatus() == PaymentStatus.PAYMENT_SUCCESS);
    }

    /**
     * Tiền hàng của đơn = tổng thành tiền các dòng sản phẩm (KHÔNG gồm phí ship),
     * để tổng doanh thu khớp với tổng theo danh mục / thương hiệu.
     * Không gọi order.calculateTotal() vì hàm đó ghi đè totalAmount của đơn.
     */
    static BigDecimal goodsAmount(Order order) {
        if (order.getOrderDetails() == null) {
            return BigDecimal.ZERO;
        }
        return order.getOrderDetails().stream()
                .map(StatisticsServiceImpl::lineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal lineAmount(OrderDetail od) {
        if (od.getSubtotal() != null) {
            return od.getSubtotal();
        }
        if (od.getUnitPrice() == null || od.getQuantity() == null) {
            return BigDecimal.ZERO;
        }
        return od.getUnitPrice().multiply(BigDecimal.valueOf(od.getQuantity()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RevenueStatisticsResponse> getRevenueStatistics(RevenuePeriod period, LocalDateTime from, LocalDateTime to) {
        RevenuePeriod effectivePeriod = period != null ? period : RevenuePeriod.MONTH;
        // Không truyền from -> tính từ đầu (cùng phạm vi với thống kê theo danh mục/thương hiệu)
        LocalDateTime start = from != null ? from : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime end = to != null ? to : LocalDateTime.now();

        if (start.isAfter(end)) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }

        List<Order> orders = orderRepository.findByOrderDateBetweenAndStatusNot(start, end, OrderStatus.CANCELLED)
                .stream()
                .filter(StatisticsServiceImpl::isRevenueOrder)
                .toList();

        DateTimeFormatter formatter = switch (effectivePeriod) {
            case DAY -> DateTimeFormatter.ofPattern("yyyy-MM-dd");
            case MONTH -> DateTimeFormatter.ofPattern("yyyy-MM");
            case YEAR -> DateTimeFormatter.ofPattern("yyyy");
        };

        Map<String, List<Order>> grouped = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getOrderDate().format(formatter)));

        return grouped.entrySet().stream()
                .map(entry -> RevenueStatisticsResponse.builder()
                        .period(entry.getKey())
                        .totalRevenue(entry.getValue().stream()
                                .map(StatisticsServiceImpl::goodsAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .totalOrders(entry.getValue().size())
                        .build())
                .sorted(Comparator.comparing(RevenueStatisticsResponse::getPeriod))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderStatusStatisticsResponse> getOrderStatusStatistics(LocalDate from, LocalDate to) {
        List<Object[]> rows;
        if (from == null && to == null) {
            rows = orderRepository.countOrdersByStatus();          // giữ hành vi cũ
        } else {
            DateRange r = resolveRange(from, to);
            rows = orderRepository.countOrdersByStatusInRange(r.start(), r.endExclusive());
        }
        return rows.stream()
                .map(row -> OrderStatusStatisticsResponse.builder()
                        .status(((OrderStatus) row[0]).name())
                        .count((Long) row[1])
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<InventoryStatisticsResponse> getInventoryStatistics(int threshold) {
        if (threshold < 0) {
            throw new AppException(ErrorCode.INVALID_KEY, "threshold phải >= 0");
        }

        return productRepository.findByStockLessThanEqualOrderByStockAsc(threshold).stream()
                .map(product -> InventoryStatisticsResponse.builder()
                        .productId(product.getProductId())
                        .name(product.getName())
                        .stock(product.getStock())
                        .status(product.getStock() != null && product.getStock() == 0 ? "OUT_OF_STOCK" : "LOW_STOCK")
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BestSellerResponse> getBestSellers(int limit, LocalDate from, LocalDate to) {
        if (limit < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE, "limit phải >= 1");
        }
        DateRange r = resolveRange(from, to);
        return orderDetailRepository.findBestSellers(r.start(), r.endExclusive(), PageRequest.of(0, limit)).stream()
                .map(row -> BestSellerResponse.builder()
                        .productId((UUID) row[0])
                        .name((String) row[1])
                        .totalSold(((Number) row[2]).longValue())
                        .revenue((BigDecimal) row[3])
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroupRevenueResponse> getRevenueByCategory(LocalDate from, LocalDate to) {
        DateRange r = resolveRange(from, to);
        return orderDetailRepository.findRevenueByCategory(r.start(), r.endExclusive()).stream()
                .map(row -> GroupRevenueResponse.builder()
                        .id((UUID) row[0])
                        .name((String) row[1])
                        .revenue((BigDecimal) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());
    }


    @Override
    @Transactional(readOnly = true)
    public List<GroupRevenueResponse> getRevenueByBrand(LocalDate from, LocalDate to) {
        DateRange r = resolveRange(from, to);
        return orderDetailRepository.findRevenueByBrand(r.start(), r.endExclusive()).stream()
                .map(row -> GroupRevenueResponse.builder()
                        .id((UUID) row[0])
                        .name((String) row[1])
                        .revenue((BigDecimal) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SummaryResponse getSummary(LocalDate from, LocalDate to) {
        // Mặc định 7 ngày gần nhất (khớp bộ lọc mặc định của dashboard)
        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate begin = from != null ? from : end.minusDays(6);
        DateRange cur = resolveRange(begin, end);

        // Kỳ trước: cùng độ dài, liền ngay trước kỳ này
        long days = ChronoUnit.DAYS.between(begin, end) + 1;
        LocalDate prevEnd = begin.minusDays(1);
        LocalDate prevBegin = prevEnd.minusDays(days - 1);
        DateRange prev = resolveRange(prevBegin, prevEnd);

        var curTotals = orderDetailRepository.sumRevenue(cur.start(), cur.endExclusive());
        var prevTotals = orderDetailRepository.sumRevenue(prev.start(), prev.endExclusive());

        BigDecimal revenue = curTotals.getRevenue() != null ? curTotals.getRevenue() : BigDecimal.ZERO;
        long orders = curTotals.getOrderCount() != null ? curTotals.getOrderCount() : 0L;
        BigDecimal prevRevenue = prevTotals.getRevenue() != null ? prevTotals.getRevenue() : BigDecimal.ZERO;
        long prevOrders = prevTotals.getOrderCount() != null ? prevTotals.getOrderCount() : 0L;

        BigDecimal avg = orders == 0 ? BigDecimal.ZERO
                : revenue.divide(BigDecimal.valueOf(orders), 0, RoundingMode.HALF_UP);

        return SummaryResponse.builder()
                .totalRevenue(revenue)
                .totalOrders(orders)
                .averageOrderValue(avg)
                .deliveredOrders(orderRepository.countByStatusInRange(OrderStatus.DELIVERED, cur.start(), cur.endExclusive()))
                .cancelledOrders(orderRepository.countByStatusInRange(OrderStatus.CANCELLED, cur.start(), cur.endExclusive()))
                .allOrders(orderRepository.countAllInRange(cur.start(), cur.endExclusive()))
                .previousRevenue(prevRevenue)
                .previousOrders(prevOrders)
                .revenueGrowthPercent(growthPercent(revenue, prevRevenue))
                .orderGrowthPercent(growthPercent(orders, prevOrders))
                // Hoàn tiền: không trừ vào doanh thu (đơn hủy vốn đã bị loại), chỉ báo cáo riêng theo ngày hoàn
                .refundedAmount(paymentRepository.sumRefundedBetween(cur.start(), cur.endExclusive()))
                .refundedCount(paymentRepository.countRefundedBetween(cur.start(), cur.endExclusive()))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerRevenueResponse> getRevenueByCustomer(LocalDate from, LocalDate to, int page, int size) {
        if (page < 0 || size < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE, "page phải >= 0 và size phải >= 1");
        }
        DateRange r = resolveRange(from, to);
        return orderDetailRepository
                .findRevenueByCustomer(r.start(), r.endExclusive(), PageRequest.of(page, size))
                .map(row -> CustomerRevenueResponse.builder()
                        .userId((UUID) row[0])
                        .fullName((String) row[1])
                        .email((String) row[2])
                        .totalOrders(((Number) row[3]).longValue())
                        .totalSpent((BigDecimal) row[4])
                        .lastOrderDate((LocalDateTime) row[5])
                        .build());
    }

    private DateRange resolveRange(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new AppException(ErrorCode.INVALID_DATE_RANGE);
        }
        LocalDateTime start = from != null ? from.atStartOfDay() : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime end = (to != null ? to : LocalDate.now()).plusDays(1).atStartOfDay();
        return new DateRange(start, end);
    }

    private static Double growthPercent(BigDecimal current, BigDecimal previous) {
        if (previous == null || previous.signum() == 0) return null;
        return current.subtract(previous).multiply(BigDecimal.valueOf(100))
                .divide(previous, 1, RoundingMode.HALF_UP).doubleValue();
    }

    private static Double growthPercent(long current, long previous) {
        return growthPercent(BigDecimal.valueOf(current), BigDecimal.valueOf(previous));
    }
}
