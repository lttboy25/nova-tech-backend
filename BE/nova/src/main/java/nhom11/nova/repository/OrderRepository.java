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

    Page<Order> getAllByUserAndStatus(User user, OrderStatus status, Pageable pageable);

    List<Order> findAllByOrderIdIn(Collection<String> orderIds);

    List<Order> findByOrderDateBetweenAndStatusNot(LocalDateTime start, LocalDateTime end, OrderStatus excludedStatus);

    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();
}
