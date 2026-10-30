package nhom11.nova.ai.document;

import jakarta.persistence.Id;
import lombok.Data;
import nhom11.nova.enums.PaymentMethod;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Document("order_drafts")
public class OrderDraft {
    @Id
    private String id;
    @Indexed
    private String userId;
    private UUID productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice, subtotal, shippingFee;
    private String recipientName, recipientPhone, shippingAddress, shippingMethod;
    private PaymentMethod paymentMethod;
    private String status;                       // PENDING | CONFIRMING | CONFIRMED | CANCELLED
    @Indexed(expireAfter = "900s")           // tự xoá sau 15 phút
    private Instant createdAt = Instant.now();
}
