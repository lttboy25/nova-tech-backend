package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.OrderDetail;
import nhom11.nova.entity.Payment;
import nhom11.nova.entity.Shipping;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.service.EmailService;
import nhom11.nova.service.OrderMailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Email xác nhận đơn hàng (văn bản thuần, gửi bất đồng bộ qua EmailService.send – @Async).
 * Gọi từ PaymentServiceImpl:
 *  - Thẻ tín dụng: sau khi thanh toán thành công.
 *  - COD: ngay sau khi tạo thanh toán (đặt hàng xong, thanh toán khi nhận hàng).
 * Lỗi soạn/gửi email chỉ ghi log, KHÔNG làm hỏng việc thanh toán.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderMailServiceImpl implements OrderMailService {

    private final EmailService emailService;
    private final OrderRepository orderRepository;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** payment: bản ghi vừa tạo/cập nhật (truyền vào vì order trong bộ nhớ có thể chưa gắn payment mới). */
    @Override
    @Transactional(readOnly = true)
    public void sendOrderConfirmation(String orderId, Payment payment) {
        try {
            Order order = orderRepository.findById(orderId).orElse(null);
            if (order == null || order.getUser() == null || order.getUser().getEmail() == null) return;
            String to = order.getUser().getEmail();
            emailService.send(to, "NOVATECH - Xác nhận đơn hàng " + order.getOrderId(),
                    buildText(order, payment != null ? payment : order.getPayment()));
        } catch (Exception e) {
            log.warn("Không gửi được email xác nhận đơn {}: {}", orderId, e.getMessage());
        }
    }

    /** Báo khách đã hoàn tiền khi đơn đã thanh toán bị hủy (gọi sau khi giao dịch hủy đơn commit). */
    @Override
    @Transactional(readOnly = true)
    public void sendRefundNotice(String orderId, Payment payment) {
        try {
            Order order = orderRepository.findById(orderId).orElse(null);
            if (order == null || order.getUser() == null || order.getUser().getEmail() == null) return;
            boolean card = payment.getPaymentMethod() == PaymentMethod.CREDIT_CARD;
            StringBuilder sb = new StringBuilder();
            sb.append("Xin chào ").append(nvl(order.getUser().getFullName(), "bạn")).append(",\n\n");
            sb.append("Đơn hàng ").append(order.getOrderId()).append(" của bạn đã được hủy và NOVATECH đã hoàn tiền.\n\n");
            sb.append("THÔNG TIN HOÀN TIỀN\n");
            sb.append("- Mã đơn hàng: ").append(order.getOrderId()).append("\n");
            sb.append("- Số tiền hoàn: ").append(money(payment.getAmount())).append("\n");
            sb.append("- Hình thức: ").append(card ? "Hoàn về thẻ đã dùng để thanh toán" : "Hoàn tiền mặt").append("\n");
            if (payment.getRefundDate() != null) {
                sb.append("- Thời gian hoàn: ").append(payment.getRefundDate().format(DT)).append("\n");
            }
            if (card) {
                sb.append("\nTiền có thể mất vài ngày làm việc để hiển thị trong tài khoản, tùy ngân hàng phát hành thẻ.\n");
            }
            sb.append("\nMọi thắc mắc vui lòng liên hệ hotline 1900 0000 hoặc email hotro@novatech.vn.\n\n");
            sb.append("Trân trọng,\nNOVATECH\n");
            emailService.send(order.getUser().getEmail(), "NOVATECH - Hoàn tiền đơn hàng " + order.getOrderId(), sb.toString());
        } catch (Exception e) {
            log.warn("Không gửi được email hoàn tiền đơn {}: {}", orderId, e.getMessage());
        }
    }

    private String buildText(Order order, Payment payment) {
        Shipping shipping = order.getShipping();
        boolean cod = payment != null && payment.getPaymentMethod() == PaymentMethod.CASH;
        boolean paid = payment != null && payment.getStatus() == PaymentStatus.PAYMENT_SUCCESS;

        StringBuilder sb = new StringBuilder();
        sb.append("Xin chào ").append(nvl(order.getUser().getFullName(), "bạn")).append(",\n\n");
        sb.append(paid
                ? "Cảm ơn bạn đã mua sắm tại NOVATECH. Chúng tôi đã nhận được thanh toán cho đơn hàng của bạn.\n"
                : "Cảm ơn bạn đã đặt hàng tại NOVATECH. Đơn hàng của bạn đã được ghi nhận.\n");
        sb.append("\n");

        sb.append("THÔNG TIN ĐƠN HÀNG\n");
        sb.append("- Mã đơn hàng: ").append(order.getOrderId()).append("\n");
        if (order.getOrderDate() != null) sb.append("- Ngày đặt: ").append(order.getOrderDate().format(DT)).append("\n");
        sb.append("\n");

        sb.append("SẢN PHẨM\n");
        BigDecimal subtotal = BigDecimal.ZERO;
        int i = 1;
        for (OrderDetail d : order.getOrderDetails()) {
            BigDecimal line = d.getSubtotal() != null ? d.getSubtotal()
                    : nvl(d.getUnitPrice(), BigDecimal.ZERO).multiply(BigDecimal.valueOf(d.getQuantity()));
            subtotal = subtotal.add(line);
            sb.append(i++).append(". ").append(d.getProduct() != null ? d.getProduct().getName() : "Sản phẩm")
                    .append(d.getVariantName() != null ? " (" + d.getVariantName() + ")" : "")
                    .append("\n   ").append(d.getQuantity()).append(" x ").append(money(d.getUnitPrice()))
                    .append(" = ").append(money(line)).append("\n");
        }
        BigDecimal fee = shipping != null ? nvl(shipping.getShippingFee(), BigDecimal.ZERO) : BigDecimal.ZERO;
        BigDecimal total = payment != null && payment.getAmount() != null ? payment.getAmount() : subtotal.add(fee);
        sb.append("\n");
        sb.append("Tạm tính:        ").append(money(subtotal)).append("\n");
        sb.append("Phí vận chuyển:  ").append(money(fee)).append("\n");
        sb.append("TỔNG CỘNG:       ").append(money(total)).append("\n\n");

        sb.append("THANH TOÁN\n");
        sb.append("- Phương thức: ").append(cod ? "Tiền mặt khi nhận hàng (COD)" : "Thẻ tín dụng").append("\n");
        sb.append("- Trạng thái: ").append(paid ? "Đã thanh toán" : "Thanh toán khi nhận hàng").append("\n");
        if (paid && payment.getPaymentDate() != null) {
            sb.append("- Thời gian thanh toán: ").append(payment.getPaymentDate().format(DT)).append("\n");
        }
        sb.append("\n");

        if (shipping != null) {
            sb.append("GIAO HÀNG\n");
            sb.append("- Người nhận: ").append(nvl(shipping.getRecipientName(), "")).append(" - ")
                    .append(nvl(shipping.getRecipientPhone(), "")).append("\n");
            sb.append("- Địa chỉ: ").append(nvl(shipping.getShippingAddress(), "")).append("\n");
            sb.append("- Hình thức: ").append("EXPRESS".equalsIgnoreCase(shipping.getShippingMethod()) ? "Giao nhanh" : "Giao tiêu chuẩn").append("\n");
            if (shipping.getTrackingNumber() != null) sb.append("- Mã vận đơn: ").append(shipping.getTrackingNumber()).append("\n");
            if (shipping.getEstimatedDeliveryDate() != null) {
                sb.append("- Dự kiến giao: ").append(shipping.getEstimatedDeliveryDate().format(D)).append("\n");
            }
            sb.append("\n");
        }

        sb.append("Xem chi tiết và theo dõi đơn hàng: ").append(frontendUrl).append("/orders/").append(order.getOrderId()).append("\n");
        sb.append("Bạn có thể tự hủy đơn khi đơn còn ở trạng thái \"Chờ xử lý\" hoặc \"Đã xác nhận\"; đơn đã thanh toán sẽ được hoàn tiền.\n\n");
        sb.append("Mọi thắc mắc vui lòng liên hệ hotline 1900 0000 hoặc email hotro@novatech.vn.\n\n");
        sb.append("Trân trọng,\nNOVATECH\n");
        return sb.toString();
    }

    private static String money(BigDecimal v) {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(v == null ? BigDecimal.ZERO : v) + "đ";
    }

    private static <T> T nvl(T v, T def) {
        return v != null ? v : def;
    }
}
