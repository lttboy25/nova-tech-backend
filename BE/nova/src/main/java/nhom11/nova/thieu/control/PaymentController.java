package nhom11.nova.thieu.control;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.thieu.dto.request.PaymentCreateRequest;
import nhom11.nova.thieu.dto.response.PaymentResponse;
import nhom11.nova.thieu.dto.response.ReceiptResponse;
import nhom11.nova.thieu.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * nova
 * Author: Vien Thieu
 * Date: 17/09/2026
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * 1. Tạo yêu cầu thanh toán, gắn với Order.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<PaymentResponse> createPayment(@RequestBody PaymentCreateRequest request) {
        return Response.<PaymentResponse>builder()
                .result(paymentService.createPayment(request))
                .build();
    }

    /**
     * 2. Xử lý thanh toán: giả lập/tích hợp cổng thanh toán.
     */
    @PostMapping("/{paymentId}/process")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<PaymentResponse> processPayment(@PathVariable UUID paymentId) {
        return Response.<PaymentResponse>builder()
                .result(paymentService.processPayment(paymentId))
                .build();
    }

    /**
     * 3. Xác nhận thanh toán, đổi PaymentStatus (dành cho Manager, ví dụ khi nhận tiền mặt).
     */
    @PostMapping("/{paymentId}/confirm")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<PaymentResponse> confirmPayment(@PathVariable UUID paymentId) {
        return Response.<PaymentResponse>builder()
                .result(paymentService.confirmPayment(paymentId))
                .build();
    }

    /**
     * 4. Xem trạng thái thanh toán theo orderId.
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<PaymentResponse> getByOrderId(@PathVariable Integer orderId) {
        return Response.<PaymentResponse>builder()
                .result(paymentService.getByOrderId(orderId))
                .build();
    }

    /**
     * Xem biên nhận (Receipt) sinh ra sau khi thanh toán thành công.
     */
    @GetMapping("/{paymentId}/receipt")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ReceiptResponse> getReceipt(@PathVariable UUID paymentId) {
        return Response.<ReceiptResponse>builder()
                .result(paymentService.getReceipt(paymentId))
                .build();
    }

    /**
     * 5. Xem lịch sử thanh toán (Manager): phân trang, lọc theo phương thức/trạng thái.
     */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Page<PaymentResponse>> getPayments(
            @RequestParam(required = false) PaymentMethod method,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);

        return Response.<Page<PaymentResponse>>builder()
                .result(paymentService.getPayments(method, status, pageable))
                .build();
    }
}
