package nhom11.nova.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.ActualDeliveryUpdateRequest;
import nhom11.nova.dto.ShippingCreateRequest;
import nhom11.nova.dto.ShippingFeeRequest;
import nhom11.nova.dto.ShippingStatusUpdateRequest;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.response.ShippingResponse;
import nhom11.nova.dto.response.ShippingTrackResponse;
import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.service.ShippingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * nova
 * Author: Vien Thieu
 * Date: 17/09/2026
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/shippings")
public class ShippingController {

    private final ShippingService shippingService;

    /**
     * 1. Tạo thông tin giao hàng: nhập địa chỉ, người nhận, phương thức ship.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ShippingResponse> createShipping(@Valid @RequestBody ShippingCreateRequest request) {
        ShippingResponse result = shippingService.createShipping(request);
        return Response.success("Tạo thông tin giao hàng thành công", result);
    }

    /**
     * 2. Tính phí giao hàng theo địa chỉ/phương thức (xem trước, chưa gắn đơn hàng).
     */
    @PostMapping("/fee")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<BigDecimal> previewShippingFee(@Valid @RequestBody ShippingFeeRequest request) {
        BigDecimal result = shippingService.previewShippingFee(request);
        return Response.success("Tính phí giao hàng thành công", result);
    }

    /**
     * 3. Cập nhật trạng thái giao hàng: PENDING -> SHIPPING -> DELIVERED/CANCELLED.
     */
    @PatchMapping("/{shippingId}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<ShippingResponse> updateStatus(@PathVariable UUID shippingId,
                                                   @Valid @RequestBody ShippingStatusUpdateRequest request) {
        ShippingResponse result = shippingService.updateStatus(shippingId, request);
        return Response.success("Cập nhật trạng thái giao hàng thành công", result);
    }

    /**
     * 4. Theo dõi vận chuyển: trả về trạng thái + tracking number.
     */
    @GetMapping("/{shippingId}/track")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ShippingTrackResponse> trackShipment(@PathVariable UUID shippingId) {
        ShippingTrackResponse result = shippingService.trackShipment(shippingId);
        return Response.success("Theo dõi vận chuyển thành công", result);
    }

    /**
     * 5. Xem danh sách giao hàng (Manager): phân trang, lọc theo trạng thái và từ khóa,
     *    đơn mới đặt hiện trước (Shipping không có createdAt nên sắp theo ngày đặt của đơn).
     */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Page<ShippingResponse>> getShippings(
            @RequestParam(required = false) ShippingStatus status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1) {
            throw new AppException(ErrorCode.INVALID_PAGE_SIZE, "page phải >= 0 và size phải >= 1");
        }
        Pageable pageable = PageRequest.of(page, Math.min(size, 100),
                Sort.by(Sort.Direction.DESC, "order.orderDate"));

        Page<ShippingResponse> result = shippingService.getShippings(status, keyword, pageable);
        return Response.success("Lấy danh sách giao hàng thành công", result);
    }

    /**
     * 6. Cập nhật ngày giao thực tế khi hoàn tất đơn hàng.
     */
    @PatchMapping("/{shippingId}/actual-delivery")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<ShippingResponse> updateActualDeliveryDate(
            @PathVariable UUID shippingId,
            @Valid @RequestBody ActualDeliveryUpdateRequest request) {
        ShippingResponse result = shippingService.updateActualDeliveryDate(shippingId, request);
        return Response.success("Cập nhật ngày giao thực tế thành công", result);
    }

    /**
     * Xem thông tin giao hàng theo orderId (khách hàng xem đơn của mình).
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ShippingResponse> getByOrderId(@PathVariable String orderId) {
        ShippingResponse result = shippingService.getByOrderId(orderId);
        return Response.success("Lấy thông tin giao hàng thành công", result);
    }
}
