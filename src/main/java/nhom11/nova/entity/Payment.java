package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "payments")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID paymentId;

    private BigDecimal amount;

    private LocalDateTime paymentDate;

    /** Thời điểm hoàn tiền (chỉ có khi status = REFUNDED). Thống kê hoàn tiền tính theo ngày này. */
    private LocalDateTime refundDate;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    private Order order;

    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = PaymentStatus.UNPAID;
        }
    }

    public void confirmPayment() {
        this.status = PaymentStatus.PAYMENT_SUCCESS;
        this.paymentDate = LocalDateTime.now();
    }

    /**
     * Xử lý thanh toán.
     * - CREDIT_CARD: giả lập gọi cổng thanh toán, nếu thành công thì xác nhận luôn.
     * - CASH: chấp nhận yêu cầu, chờ Manager xác nhận khi giao hàng thành công.
     */
    public boolean processPayment() {
        if (this.status == PaymentStatus.PAYMENT_SUCCESS) {
            return true;
        }

        if (this.paymentMethod == PaymentMethod.CREDIT_CARD) {
            boolean gatewaySuccess = simulateGateway();
            if (gatewaySuccess) {
                confirmPayment();
            }
            return gatewaySuccess;
        }

        // CASH: giữ trạng thái UNPAID, sẽ được confirmPayment() khi giao hàng xong
        return true;
    }

    private boolean simulateGateway() {
        // Giả lập cổng thanh toán luôn thành công (demo/không tích hợp cổng thật)
        return true;
    }

    /**
     * Hoàn tiền toàn bộ cho giao dịch đã thanh toán thành công.
     * Trả về false nếu cổng hoàn tiền từ chối; không đổi trạng thái khi chưa thanh toán.
     */
    public boolean refund() {
        if (this.status != PaymentStatus.PAYMENT_SUCCESS) {
            return false;
        }
        boolean gatewaySuccess = simulateRefundGateway();
        if (gatewaySuccess) {
            this.status = PaymentStatus.REFUNDED;
            this.refundDate = LocalDateTime.now();
        }
        return gatewaySuccess;
    }

    private boolean simulateRefundGateway() {
        // Giả lập cổng hoàn tiền luôn thành công (demo/không tích hợp cổng thật)
        return true;
    }
}
