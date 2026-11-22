package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.ShippingStatus;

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
@Table(name = "shippings")
public class Shipping {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID shippingId;

    private String recipientName;

    private String recipientPhone;

    private String shippingAddress;

    private String shippingMethod;

    private BigDecimal shippingFee;

    private String trackingNumber;

    private LocalDateTime estimatedDeliveryDate;

    private LocalDateTime actualDeliveryDate;

    @Enumerated(EnumType.STRING)
    private ShippingStatus status;

    @OneToOne
    @JoinColumn(name = "order_id", unique = true)
    private Order order;

    private static final BigDecimal BASE_FEE = BigDecimal.valueOf(15000);
    private static final BigDecimal EXPRESS_SURCHARGE = BigDecimal.valueOf(20000);
    private static final BigDecimal FAR_DISTANCE_SURCHARGE = BigDecimal.valueOf(10000);

    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = ShippingStatus.PENDING;
        }
        if (this.trackingNumber == null) {
            this.trackingNumber = generateTrackingNumber();
        }
        if (this.shippingFee == null) {
            calculateShippingFee();
        }
        if (this.estimatedDeliveryDate == null) {
            this.estimatedDeliveryDate = LocalDateTime.now().plusDays(isExpress() ? 2 : 5);
        }
    }

    private String generateTrackingNumber() {
        return "NT" + System.currentTimeMillis();
    }

    /**
     * Tính phí giao hàng dựa trên địa chỉ (khu vực trung tâm hay không) và phương thức ship.
     */

    private boolean isExpress() {
        return this.shippingMethod != null && this.shippingMethod.equalsIgnoreCase("EXPRESS");
    }

    private boolean isMajorCity(String address) {
        String lower = address.toLowerCase();
        return lower.contains("hà nội") || lower.contains("ha noi")
                || lower.contains("hồ chí minh") || lower.contains("ho chi minh") || lower.contains("hcm")
                || lower.contains("đà nẵng") || lower.contains("da nang");
    }

    public BigDecimal calculateShippingFee() {
        BigDecimal fee = BASE_FEE;

        if (isExpress()) {
            fee = fee.add(EXPRESS_SURCHARGE);
        }

        if (shippingAddress != null && !isMajorCity(shippingAddress)) {
            fee = fee.add(FAR_DISTANCE_SURCHARGE);
        }

        this.shippingFee = fee;
        return fee;
    }

    /**
     * Luồng hợp lệ: PENDING -> SHIPPING -> DELIVERED; PENDING/SHIPPING -> CANCELLED.
     * DELIVERED và CANCELLED là trạng thái cuối, không chuyển tiếp/ngược được.
     */
    public boolean canTransitionTo(ShippingStatus next) {
        if (next == null) {
            return false;
        }
        ShippingStatus current = this.status != null ? this.status : ShippingStatus.PENDING;
        return switch (current) {
            case PENDING -> next == ShippingStatus.SHIPPING || next == ShippingStatus.CANCELLED;
            case SHIPPING -> next == ShippingStatus.DELIVERED || next == ShippingStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    public void updateStatus(ShippingStatus status) {
        this.status = status;
        if (status == ShippingStatus.DELIVERED && this.actualDeliveryDate == null) {
            this.actualDeliveryDate = LocalDateTime.now();
        }
    }

    public String trackShipment() {
        return String.format(
                "Mã vận đơn: %s - Trạng thái: %s - Dự kiến giao: %s%s",
                this.trackingNumber,
                this.status,
                this.estimatedDeliveryDate,
                this.actualDeliveryDate != null ? " - Đã giao: " + this.actualDeliveryDate : ""
        );
    }
}
