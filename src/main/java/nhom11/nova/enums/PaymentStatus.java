package nhom11.nova.enums;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 08/09/2026
 */
public enum PaymentStatus {
    UNPAID,
    PAYMENT_SUCCESS,
    REFUNDED          // đã hoàn tiền: đơn bị hủy khi còn PENDING/CONFIRMED sau khi đã thanh toán
}
