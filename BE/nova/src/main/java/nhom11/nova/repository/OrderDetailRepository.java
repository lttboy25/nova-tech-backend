package nhom11.nova.repository;

import nhom11.nova.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, UUID> {
}
