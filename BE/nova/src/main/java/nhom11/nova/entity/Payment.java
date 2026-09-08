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

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    private Order order;

    public void confirmPayment() {
        this.status = PaymentStatus.PAYMENT_SUCCESS;
        this.paymentDate = LocalDateTime.now();
    }
}
