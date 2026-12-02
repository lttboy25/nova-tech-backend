package nhom11.nova.repository;

import nhom11.nova.entity.Payment;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByOrder_OrderId(String orderId);
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);
    Page<Payment> findByPaymentMethod(PaymentMethod paymentMethod, Pageable pageable);
    Page<Payment> findByPaymentMethodAndStatus(PaymentMethod paymentMethod, PaymentStatus status, Pageable pageable);

    /** Tổng tiền đã hoàn trong [from, to) – tính theo ngày hoàn tiền. */
    @Query("""
            SELECT COALESCE(SUM(p.amount), 0) FROM Payment p
            WHERE p.status = nhom11.nova.enums.PaymentStatus.REFUNDED
              AND p.refundDate >= :from AND p.refundDate < :to
            """)
    BigDecimal sumRefundedBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    /** Số giao dịch đã hoàn trong [from, to). */
    @Query("""
            SELECT COUNT(p) FROM Payment p
            WHERE p.status = nhom11.nova.enums.PaymentStatus.REFUNDED
              AND p.refundDate >= :from AND p.refundDate < :to
            """)
    long countRefundedBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
