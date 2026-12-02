package nhom11.nova.dto.receipt;

import lombok.*;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReceiptResponseDTO {
    private UUID receiptId;
    private BigDecimal amount;
    private String note;

    private UUID paymentId;
    private LocalDateTime paymentDate;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private LocalDateTime refundDate;   // có khi đơn đã hủy và hoàn tiền

    private String orderId;
    private String customerName;
    private String customerEmail;
}
