package nhom11.nova.repository;

import nhom11.nova.entity.Receipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, UUID>, JpaSpecificationExecutor<Receipt> {
    Optional<Receipt> findByPaymentOrderOrderId(String paymentOrderOrderId);
}
