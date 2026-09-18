package nhom11.nova.entity;

import jakarta.persistence.*;
import lombok.*;
import nhom11.nova.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
@Table(name = "orders")
public class Order {
    @Id
    private String orderId;

    private LocalDateTime orderDate;

    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToOne(mappedBy = "order")
    private Payment payment;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Builder.Default
    @OneToMany(
            mappedBy = "order",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<OrderDetail> orderDetails = new ArrayList<>();

    @OneToOne(mappedBy = "order")
    private Shipping shipping;

    @PrePersist
    public void onCreate() {
        if(this.orderDate == null){
            this.orderDate = LocalDateTime.now();
        }

        if (this.status == null) {
            this.status = OrderStatus.PENDING;
        }
    }

    public void cancel() {
        if(this.status == OrderStatus.PENDING || this.status == OrderStatus.CONFIRMED){
            this.status = OrderStatus.CANCELLED;
        }else{
            throw new RuntimeException("Đơn hàng đang vận chuyển, không thể hủy đơn!");
        }
    }

    public BigDecimal calculateTotal() {
        if (orderDetails == null) {
            return BigDecimal.ZERO;
        }

        this.totalAmount = orderDetails.stream()
                .map(OrderDetail::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return this.totalAmount;
    }

    public void updateStatus(OrderStatus status) {
        this.status = status;
    }

    public void addOrderDetail(OrderDetail orderDetail){
        orderDetails.add(orderDetail);
        orderDetail.setOrder(this);
    }
}
