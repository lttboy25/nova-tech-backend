package nhom11.nova.repository;

import nhom11.nova.entity.Receipt;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReceiptRepository extends JpaRepository<Receipt, UUID>, JpaSpecificationExecutor<Receipt> {
    Optional<Receipt> findByPayment_PaymentId(UUID paymentId);

    Optional<Receipt> findByPayment_Order_OrderId(String orderId);
}
