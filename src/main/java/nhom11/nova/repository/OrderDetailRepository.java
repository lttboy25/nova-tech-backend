package nhom11.nova.repository;

import nhom11.nova.entity.OrderDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, UUID> {

    /** Phải khớp StatisticsServiceImpl.isRevenueOrder(): không hủy VÀ (DELIVERED hoặc PAYMENT_SUCCESS). */
    String REVENUE_CONDITION = """
            o.status <> nhom11.nova.enums.OrderStatus.CANCELLED
            AND (o.status = nhom11.nova.enums.OrderStatus.DELIVERED
                 OR p.status = nhom11.nova.enums.PaymentStatus.PAYMENT_SUCCESS)
            AND o.orderDate >= :from AND o.orderDate < :to
            """;

    interface RevenueTotals {
        BigDecimal getRevenue();
        Long getOrderCount();
    }

    // ===== Tổng doanh thu + số đơn trong khoảng (dùng cho summary) =====
    @Query("""
            SELECT SUM(od.subtotal) AS revenue, COUNT(DISTINCT o.orderId) AS orderCount
            FROM OrderDetail od
            JOIN od.order o
            LEFT JOIN o.payment p
            WHERE
            """ + REVENUE_CONDITION)
    RevenueTotals sumRevenue(@Param("from") LocalDateTime from,
                             @Param("to") LocalDateTime to);

    // ===== Sản phẩm bán chạy =====
    @Query("""
            SELECT pr.productId, pr.name, SUM(od.quantity), SUM(od.subtotal)
            FROM OrderDetail od
            JOIN od.order o
            LEFT JOIN o.payment p
            JOIN od.product pr
            WHERE
            """ + REVENUE_CONDITION + """
            GROUP BY pr.productId, pr.name
            ORDER BY SUM(od.quantity) DESC
            """)
    List<Object[]> findBestSellers(@Param("from") LocalDateTime from,
                                   @Param("to") LocalDateTime to,
                                   Pageable pageable);

    // ===== Bán chạy cho trang khách (GET /products/best-sellers) =====
    // Khác thống kê doanh thu: tính MỌI đơn chưa bị hủy (kể cả COD đang chờ giao),
    // có thể lọc theo danh mục. Trả [productId, tổng số lượng đã bán].
    @Query("""
            SELECT pr.productId, SUM(od.quantity)
            FROM OrderDetail od
            JOIN od.order o
            JOIN od.product pr
            WHERE o.status <> nhom11.nova.enums.OrderStatus.CANCELLED
              AND o.orderDate >= :from
              AND (:categoryId IS NULL OR pr.category.categoryId = :categoryId)
            GROUP BY pr.productId
            ORDER BY SUM(od.quantity) DESC
            """)
    List<Object[]> findTopSoldProducts(@Param("from") LocalDateTime from,
                                       @Param("categoryId") UUID categoryId,
                                       Pageable pageable);

    // ===== Doanh thu theo danh mục =====
    @Query("""
            SELECT c.categoryId, c.categoryName, SUM(od.subtotal), SUM(od.quantity)
            FROM OrderDetail od
            JOIN od.order o
            LEFT JOIN o.payment p
            JOIN od.product pr
            JOIN pr.category c
            WHERE
            """ + REVENUE_CONDITION + """
            GROUP BY c.categoryId, c.categoryName
            ORDER BY SUM(od.subtotal) DESC
            """)
    List<Object[]> findRevenueByCategory(@Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to);

    // ===== Doanh thu theo thương hiệu =====
    @Query("""
            SELECT b.brandId, b.brandName, SUM(od.subtotal), SUM(od.quantity)
            FROM OrderDetail od
            JOIN od.order o
            LEFT JOIN o.payment p
            JOIN od.product pr
            JOIN pr.brand b
            WHERE
            """ + REVENUE_CONDITION + """
            GROUP BY b.brandId, b.brandName
            ORDER BY SUM(od.subtotal) DESC
            """)
    List<Object[]> findRevenueByBrand(@Param("from") LocalDateTime from,
                                      @Param("to") LocalDateTime to);

    // ===== Doanh thu theo khách hàng (phân trang) =====
    @Query(value = """
            SELECT u.id, u.fullName, u.email,
                   COUNT(DISTINCT o.orderId), SUM(od.subtotal), MAX(o.orderDate)
            FROM OrderDetail od
            JOIN od.order o
            JOIN o.user u
            LEFT JOIN o.payment p
            WHERE
            """ + REVENUE_CONDITION + """
            GROUP BY u.id, u.fullName, u.email
            ORDER BY SUM(od.subtotal) DESC
            """,
            countQuery = """
            SELECT COUNT(DISTINCT u.id)
            FROM OrderDetail od
            JOIN od.order o
            JOIN o.user u
            LEFT JOIN o.payment p
            WHERE
            """ + REVENUE_CONDITION)
    Page<Object[]> findRevenueByCustomer(@Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to,
                                         Pageable pageable);
}