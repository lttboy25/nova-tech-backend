package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.service.ReceiptService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/receipts")
public class ReceiptController {
    private final ReceiptService receiptService;

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public Response<ReceiptResponseDTO> getByOrder(@PathVariable String orderId) {
        return Response.success("Lấy hóa đơn thành công", receiptService.getByOrderId(orderId));
    }

    // Dữ liệu in: FE dùng response này để render trang in và gọi window.print().
    @GetMapping("/orders/{orderId}/print")
    @PreAuthorize("hasAnyRole('CUSTOMER','MANAGER')")
    public Response<ReceiptResponseDTO> printData(@PathVariable String orderId) {
        return Response.success("Lấy dữ liệu in hóa đơn thành công", receiptService.getByOrderId(orderId));
    }

    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Page<ReceiptResponseDTO>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new nhom11.nova.exception.AppException(nhom11.nova.exception.ErrorCode.INVALID_PAGE_SIZE);
        }
        return Response.success("Lấy danh sách hóa đơn thành công", receiptService.getAll(
                fromDate, toDate, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "payment.paymentDate"))));
    }
}
