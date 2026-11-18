package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.OrderDetail;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.dto.response.BestSellerResponse;
import nhom11.nova.dto.response.GroupRevenueResponse;
import nhom11.nova.dto.response.InventoryStatisticsResponse;
import nhom11.nova.dto.response.OrderStatusStatisticsResponse;
import nhom11.nova.dto.response.RevenueStatisticsResponse;
import nhom11.nova.enums.RevenuePeriod;
import nhom11.nova.repository.OrderDetailRepository;
import nhom11.nova.service.StatisticsService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
    public List<OrderStatusStatisticsResponse> getOrderStatusStatistics() {
        return orderRepository.countOrdersByStatus().stream()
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
    public List<BestSellerResponse> getBestSellers(int limit) {
        if (limit < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE, "limit phải >= 1");
        }

        Pageable pageable = PageRequest.of(0, limit);

        return orderDetailRepository.findBestSellers(pageable).stream()
                .map(row -> BestSellerResponse.builder()
                        .productId((UUID) row[0])
                        .name((String) row[1])
                        .totalSold(((Number) row[2]).longValue())
                        .revenue((BigDecimal) row[3])
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupRevenueResponse> getRevenueByCategory() {
        return orderDetailRepository.findRevenueByCategory().stream()
                .map(row -> GroupRevenueResponse.builder()
                        .id((UUID) row[0])
                        .name((String) row[1])
                        .revenue((BigDecimal) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupRevenueResponse> getRevenueByBrand() {
        return orderDetailRepository.findRevenueByBrand().stream()
                .map(row -> GroupRevenueResponse.builder()
                        .id((UUID) row[0])
                        .name((String) row[1])
                        .revenue((BigDecimal) row[2])
                        .quantitySold(((Number) row[3]).longValue())
                        .build())
                .collect(Collectors.toList());
    }
}
