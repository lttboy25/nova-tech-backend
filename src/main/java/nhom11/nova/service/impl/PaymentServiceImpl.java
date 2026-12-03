package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.PaymentCreateRequest;
import nhom11.nova.dto.response.PaymentResponse;
import nhom11.nova.dto.response.ReceiptResponse;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.Payment;
import nhom11.nova.entity.Receipt;
import nhom11.nova.enums.OrderStatus;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.repository.PaymentRepository;
import nhom11.nova.repository.ReceiptRepository;
import nhom11.nova.service.OrderMailService;
import nhom11.nova.service.PaymentService;
import nhom11.nova.util.OrderIdValidator;
import nhom11.nova.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final ReceiptRepository receiptRepository;
    private final OrderMailService orderMailService;

    @Override
    public PaymentResponse createPayment(PaymentCreateRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        checkOwnership(order);
        ensureOrderNotCancelled(order);

        if (paymentRepository.findByOrder_OrderId(order.getOrderId()).isPresent()) {
            throw new AppException(ErrorCode.PAYMENT_ALREADY_EXISTS);
        }

        BigDecimal amount = order.getTotalAmount() != null
                ? order.getTotalAmount()
                : order.calculateTotal();

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(request.getPaymentMethod())
                .build();

        Payment saved = paymentRepository.save(payment);
        // COD: đặt hàng xong (thanh toán khi nhận hàng) -> gửi email xác nhận đơn ngay
        if (saved.getPaymentMethod() == PaymentMethod.CASH) {
            orderMailService.sendOrderConfirmation(order.getOrderId(), saved);
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(UUID paymentId) {
        Payment payment = getOwnedPayment(paymentId);
        ensureOrderNotCancelled(payment.getOrder());

        if (payment.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            throw new AppException(ErrorCode.PAYMENT_ALREADY_PROCESSED);
        }

        // COD không đi qua cổng thanh toán: tiền mặt do Manager xác nhận (confirm) khi giao hàng xong
        if (payment.getPaymentMethod() == PaymentMethod.CASH) {
            throw new AppException(ErrorCode.PAYMENT_METHOD_NOT_PROCESSABLE,
                    "Thanh toán khi nhận hàng (COD) không xử lý qua cổng thanh toán, "
                            + "quản lý sẽ xác nhận khi giao hàng thành công");
        }

        boolean success = payment.processPayment();
        if (!success) {
            throw new AppException(ErrorCode.PAYMENT_FAILED);
        }

        Payment saved = paymentRepository.save(payment);

        if (saved.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            generateReceiptIfAbsent(saved);
            // Thẻ tín dụng thanh toán thành công -> gửi email xác nhận đơn (đã thanh toán)
            orderMailService.sendOrderConfirmation(saved.getOrder().getOrderId(), saved);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse confirmPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        ensureOrderNotCancelled(payment.getOrder());

        // Xác nhận lại giao dịch đã thành công -> 409, không cập nhật lại ngày thanh toán / không tạo hóa đơn trùng
        if (payment.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            throw new AppException(ErrorCode.PAYMENT_ALREADY_PROCESSED,
                    "Giao dịch đã được xác nhận thành công trước đó");
        }

        payment.confirmPayment();
        Payment saved = paymentRepository.save(payment);

        if (saved.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            generateReceiptIfAbsent(saved);
        }

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getByOrderId(String orderId) {
        OrderIdValidator.requireValid(orderId);

        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND,
                        "Đơn hàng chưa có thông tin thanh toán"));

        checkOwnership(payment.getOrder());

        return toResponse(payment);
    }

    @Override
    public Page<PaymentResponse> getPayments(PaymentMethod method, PaymentStatus status, Pageable pageable) {
        Page<Payment> page;

        if (method != null && status != null) {
            page = paymentRepository.findByPaymentMethodAndStatus(method, status, pageable);
        } else if (method != null) {
            page = paymentRepository.findByPaymentMethod(method, pageable);
        } else if (status != null) {
            page = paymentRepository.findByStatus(status, pageable);
        } else {
            page = paymentRepository.findAll(pageable);
        }

        return page.map(this::toResponse);
    }

    @Override
    public ReceiptResponse getReceipt(UUID paymentId) {
        Payment payment = getOwnedPayment(paymentId);

        Receipt receipt = receiptRepository.findByPayment_PaymentId(payment.getPaymentId())
                .orElseThrow(() -> new AppException(ErrorCode.RECEIPT_NOT_FOUND));

        return ReceiptResponse.builder()
                .receiptId(receipt.getReceiptId())
                .paymentId(payment.getPaymentId())
                .amount(receipt.getAmount())
                .note(receipt.getNote())
                .build();
    }

    @Override
    @Transactional
    public boolean refundIfPaid(Order order) {
        Payment payment = order.getPayment();
        if (payment == null || payment.getStatus() != PaymentStatus.PAYMENT_SUCCESS) {
            return false; // chưa thu tiền (COD chưa giao, thẻ chưa thanh toán) -> không có gì để hoàn
        }

        // Cổng hoàn tiền lỗi -> ném lỗi để rollback cả việc hủy đơn + hoàn kho (không có đơn hủy mà chưa hoàn tiền)
        if (!payment.refund()) {
            throw new AppException(ErrorCode.PAYMENT_REFUND_FAILED);
        }
        Payment saved = paymentRepository.save(payment);

        // Chỉ gửi email khi giao dịch hủy đơn đã commit, tránh báo "đã hoàn tiền" rồi bị rollback
        String orderId = order.getOrderId();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    orderMailService.sendRefundNotice(orderId, saved);
                }
            });
        } else {
            orderMailService.sendRefundNotice(orderId, saved);
        }
        return true;
    }

    private void generateReceiptIfAbsent(Payment payment) {
        if (receiptRepository.findByPayment_PaymentId(payment.getPaymentId()).isEmpty()) {
            receiptRepository.save(Receipt.generateReceipt(payment));
        }
    }

    private Payment getOwnedPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        checkOwnership(payment.getOrder());

        return payment;
    }

    private void ensureOrderNotCancelled(Order order) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.PAYMENT_ORDER_CANCELLED,
                    "Đơn hàng " + order.getOrderId() + " đã bị hủy, không thể thanh toán");
        }
    }

    private void checkOwnership(Order order) {
        if (!SecurityUtils.isManager() && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new AppException(ErrorCode.ORDER_ACCESS_DENIED);
        }
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .orderId(payment.getOrder().getOrderId())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .refundDate(payment.getRefundDate())
                .build();
    }
}
