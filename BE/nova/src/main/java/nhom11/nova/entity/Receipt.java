package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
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
@Table(name = "receipts")
public class Receipt {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID receiptId;

    private BigDecimal amount;

    private String note;

    @OneToOne
    @JoinColumn(name = "payment_id", unique = true)
    private Payment payment;

    /**
     * Sinh biên nhận từ một Payment đã xử lý.
     */
    public static Receipt generateReceipt(Payment payment) {
        return Receipt.builder()
                .payment(payment)
                .amount(payment.getAmount())
                .note("Thanh toán qua " + payment.getPaymentMethod())
                .build();
    }
}
