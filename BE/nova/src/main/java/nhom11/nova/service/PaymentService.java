package nhom11.nova.service;

import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.dto.PaymentCreateRequest;
import nhom11.nova.dto.response.PaymentResponse;
import nhom11.nova.dto.response.ReceiptResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PaymentService {

    PaymentResponse createPayment(PaymentCreateRequest request);

    PaymentResponse processPayment(UUID paymentId);

    PaymentResponse confirmPayment(UUID paymentId);

    PaymentResponse getByOrderId(String orderId);

    Page<PaymentResponse> getPayments(PaymentMethod method, PaymentStatus status, Pageable pageable);

    ReceiptResponse getReceipt(UUID paymentId);
}
