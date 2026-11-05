package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Order;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.entity.Payment;
import nhom11.nova.entity.Receipt;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.dto.PaymentCreateRequest;
import nhom11.nova.dto.response.PaymentResponse;
import nhom11.nova.dto.response.ReceiptResponse;
import nhom11.nova.repository.PaymentRepository;
import nhom11.nova.repository.ReceiptRepository;
import nhom11.nova.service.PaymentService;
import nhom11.nova.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        checkOwnership(order);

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

        return toResponse(paymentRepository.save(payment));
    }

    @Override
    @Transactional
    public PaymentResponse processPayment(UUID paymentId) {
        Payment payment = getOwnedPayment(paymentId);

        if (payment.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            throw new AppException(ErrorCode.PAYMENT_ALREADY_PROCESSED);
        }

        boolean success = payment.processPayment();
        if (!success) {
            throw new AppException(ErrorCode.PAYMENT_FAILED);
        }

        Payment saved = paymentRepository.save(payment);

        if (saved.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            generateReceiptIfAbsent(saved);
        }

        return toResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse confirmPayment(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new AppException(ErrorCode.PAYMENT_NOT_FOUND));

        payment.confirmPayment();
        Payment saved = paymentRepository.save(payment);

        if (saved.getStatus() == PaymentStatus.PAYMENT_SUCCESS) {
            generateReceiptIfAbsent(saved);
        }

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getByOrderId(String orderId) {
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
                .build();
    }
}
