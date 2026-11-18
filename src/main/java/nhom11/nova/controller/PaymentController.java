package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.PaymentCreateRequest;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.response.PaymentResponse;
import nhom11.nova.dto.response.ReceiptResponse;
import nhom11.nova.enums.PaymentMethod;
import nhom11.nova.enums.PaymentStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.service.PaymentService;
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
    public Response<PaymentResponse> createPayment(@Valid @RequestBody PaymentCreateRequest request) {
        PaymentResponse result = paymentService.createPayment(request);
        return Response.success("Tạo yêu cầu thanh toán thành công", result);
    }

    /**
     * 2. Xử lý thanh toán: giả lập/tích hợp cổng thanh toán.
     */
    @PostMapping("/{paymentId}/process")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<PaymentResponse> processPayment(@PathVariable UUID paymentId) {
        PaymentResponse result = paymentService.processPayment(paymentId);
        return Response.success("Xử lý thanh toán thành công", result);
    }

    /**
     * 3. Xác nhận thanh toán, đổi PaymentStatus (dành cho Manager, ví dụ khi nhận tiền mặt).
     */
    @PostMapping("/{paymentId}/confirm")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<PaymentResponse> confirmPayment(@PathVariable UUID paymentId) {
        PaymentResponse result = paymentService.confirmPayment(paymentId);
        return Response.success("Xác nhận thanh toán thành công", result);
    }

    /**
     * 4. Xem trạng thái thanh toán theo orderId.
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<PaymentResponse> getByOrderId(@PathVariable String orderId) {
        PaymentResponse result = paymentService.getByOrderId(orderId);
        return Response.success("Lấy thông tin thanh toán thành công", result);
    }

    /**
     * Xem biên nhận (Receipt) sinh ra sau khi thanh toán thành công.
     */
    @GetMapping("/{paymentId}/receipt")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ReceiptResponse> getReceipt(@PathVariable UUID paymentId) {
        ReceiptResponse result = paymentService.getReceipt(paymentId);
        return Response.success("Lấy biên nhận thành công", result);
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
        if (page < 0 || size < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE, "page phải >= 0 và size phải >= 1");
        }
        Pageable pageable = PageRequest.of(page, size);

        Page<PaymentResponse> result = paymentService.getPayments(method, status, pageable);
        return Response.success("Lấy lịch sử thanh toán thành công", result);
    }
}
