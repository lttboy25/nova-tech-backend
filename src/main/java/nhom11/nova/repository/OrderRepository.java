package nhom11.nova.repository;

import nhom11.nova.entity.Order;
import nhom11.nova.entity.User;
import nhom11.nova.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, String>, JpaSpecificationExecutor<Order> {
    int countOrderByOrderIdStartsWith(String orderId);

    // Tài khoản đã có đơn hàng (mọi trạng thái, kể cả đã hủy) -> không được xóa
    boolean existsByUser_Id(UUID userId);

    Page<Order> getAllByUserAndStatus(User user, OrderStatus status, Pageable pageable);

    List<Order> findAllByOrderIdIn(Collection<String> orderIds);

    List<Order> findByOrderDateBetweenAndStatusNot(LocalDateTime start, LocalDateTime end, OrderStatus excludedStatus);

    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();

    @Query("""
        SELECT o.status, COUNT(o) FROM Order o
        WHERE o.orderDate >= :from AND o.orderDate < :to
        GROUP BY o.status
        """)
    List<Object[]> countOrdersByStatusInRange(@Param("from") LocalDateTime from,
                                              @Param("to") LocalDateTime to);

    @Query("""
        SELECT COUNT(o) FROM Order o
        WHERE o.status = :status AND o.orderDate >= :from AND o.orderDate < :to
        """)
    long countByStatusInRange(@Param("status") OrderStatus status,
                              @Param("from") LocalDateTime from,
                              @Param("to") LocalDateTime to);

    @Query("""
        SELECT COUNT(o) FROM Order o
        WHERE o.orderDate >= :from AND o.orderDate < :to
        """)
    long countAllInRange(@Param("from") LocalDateTime from,
                         @Param("to") LocalDateTime to);
}
