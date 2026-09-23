package nhom11.nova.thieu.repository;

import nhom11.nova.entity.Shipping;
import nhom11.nova.enums.ShippingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShippingRepository extends JpaRepository<Shipping, UUID> {
    Optional<Shipping> findByOrder_OrderId(Integer orderId);
    Page<Shipping> findByStatus(ShippingStatus status, Pageable pageable);
}
