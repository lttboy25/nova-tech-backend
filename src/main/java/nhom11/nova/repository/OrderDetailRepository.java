package nhom11.nova.repository;

import nhom11.nova.entity.OrderDetail;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, UUID> {

    // Chỉ tính đơn hợp lệ: không bị hủy VÀ (đã giao hoặc đã thanh toán) — khớp StatisticsServiceImpl.isRevenueOrder
    @Query("""
            SELECT p.productId, p.name, SUM(od.quantity), SUM(od.subtotal)
            FROM OrderDetail od JOIN od.order o LEFT JOIN o.payment pay JOIN od.product p
            WHERE o.status <> nhom11.nova.enums.OrderStatus.CANCELLED
              AND (o.status = nhom11.nova.enums.OrderStatus.DELIVERED
                   OR pay.status = nhom11.nova.enums.PaymentStatus.PAYMENT_SUCCESS)
            GROUP BY p.productId, p.name
            ORDER BY SUM(od.quantity) DESC
            """)
    List<Object[]> findBestSellers(Pageable pageable);

    @Query("""
            SELECT c.categoryId, c.categoryName, SUM(od.subtotal), SUM(od.quantity)
            FROM OrderDetail od JOIN od.order o LEFT JOIN o.payment pay JOIN od.product p JOIN p.category c
            WHERE o.status <> nhom11.nova.enums.OrderStatus.CANCELLED
              AND (o.status = nhom11.nova.enums.OrderStatus.DELIVERED
                   OR pay.status = nhom11.nova.enums.PaymentStatus.PAYMENT_SUCCESS)
            GROUP BY c.categoryId, c.categoryName
            ORDER BY SUM(od.subtotal) DESC
            """)
    List<Object[]> findRevenueByCategory();

    @Query("""
            SELECT b.brandId, b.brandName, SUM(od.subtotal), SUM(od.quantity)
            FROM OrderDetail od JOIN od.order o LEFT JOIN o.payment pay JOIN od.product p JOIN p.brand b
            WHERE o.status <> nhom11.nova.enums.OrderStatus.CANCELLED
              AND (o.status = nhom11.nova.enums.OrderStatus.DELIVERED
                   OR pay.status = nhom11.nova.enums.PaymentStatus.PAYMENT_SUCCESS)
            GROUP BY b.brandId, b.brandName
            ORDER BY SUM(od.subtotal) DESC
            """)
    List<Object[]> findRevenueByBrand();
}
