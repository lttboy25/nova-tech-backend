package nhom11.nova.thieu.repository;

import nhom11.nova.entity.Payment;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByOrder_OrderId(Integer orderId);
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);
    Page<Payment> findByPaymentMethod(PaymentMethod paymentMethod, Pageable pageable);
    Page<Payment> findByPaymentMethodAndStatus(PaymentMethod paymentMethod, PaymentStatus status, Pageable pageable);
}
