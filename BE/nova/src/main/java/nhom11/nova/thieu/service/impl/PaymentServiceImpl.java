package nhom11.nova.thieu.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.Payment;
import nhom11.nova.entity.Receipt;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.thieu.dto.request.PaymentCreateRequest;
import nhom11.nova.thieu.dto.response.PaymentResponse;
import nhom11.nova.thieu.dto.response.ReceiptResponse;
import nhom11.nova.thieu.repository.OrderRepository;
import nhom11.nova.thieu.repository.PaymentRepository;
import nhom11.nova.thieu.repository.ReceiptRepository;
import nhom11.nova.thieu.service.PaymentService;
import nhom11.nova.thieu.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final ReceiptRepository receiptRepository;

    @Override
    public PaymentResponse createPayment(PaymentCreateRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        checkOwnership(order);

        if (paymentRepository.findByOrder_OrderId(order.getOrderId()).isPresent()) {
            throw new RuntimeException("Đơn hàng đã có yêu cầu thanh toán");
        }

        BigDecimal amount = order.getTotalAmount() != null
                ? order.getTotalAmount()
                : order.calculateTotal();

        Payment payment = Payment.builder()
                .order(order)
                .amount(amount)
                .paymentMethod(request.getPaymentMethod())
                .build();

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    public PaymentResponse processPayment(UUID paymentId) {
        Payment payment = getOwnedPayment(paymentId);

        if (payment.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            throw new RuntimeException("Thanh toán đã được xử lý trước đó");
        }

        boolean success = payment.processPayment();
        Payment saved = paymentRepository.save(payment);

        if (success && saved.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            generateReceiptIfAbsent(saved);
        }

        return toResponse(saved);
    }

    @Override
    public PaymentResponse confirmPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thanh toán"));

        payment.confirmPayment();
        Payment saved = paymentRepository.save(payment);

        generateReceiptIfAbsent(saved);

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getByOrderId(Integer orderId) {
        Payment payment = paymentRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng chưa có thông tin thanh toán"));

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
                .orElseThrow(() -> new RuntimeException("Thanh toán chưa có biên nhận"));

        return ReceiptResponse.builder()
                .receiptId(receipt.getReceiptId())
                .paymentId(payment.getPaymentId())
                .amount(receipt.getAmount())
                .note(receipt.getNote())
                .build();
    }

    private void generateReceiptIfAbsent(Payment payment) {
        if (receiptRepository.findByPayment_PaymentId(payment.getPaymentId()).isEmpty()) {
            receiptRepository.save(Receipt.generateReceipt(payment));
        }
    }

    private Payment getOwnedPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thanh toán"));

        checkOwnership(payment.getOrder());

        return payment;
    }

    private void checkOwnership(Order order) {
        if (!SecurityUtils.isManager() && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new RuntimeException("Bạn không có quyền thao tác trên đơn hàng này");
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
                .build();
    }
}
