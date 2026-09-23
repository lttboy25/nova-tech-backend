package nhom11.nova.thieu.control;

import lombok.RequiredArgsConstructor;
import nhom11.nova.auth.dto.response.Response;
import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.thieu.dto.request.ActualDeliveryUpdateRequest;
import nhom11.nova.thieu.dto.request.ShippingCreateRequest;
import nhom11.nova.thieu.dto.request.ShippingFeeRequest;
import nhom11.nova.thieu.dto.request.ShippingStatusUpdateRequest;
import nhom11.nova.thieu.dto.response.ShippingResponse;
import nhom11.nova.thieu.dto.response.ShippingTrackResponse;
import nhom11.nova.thieu.service.ShippingService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
    public Response<ShippingResponse> createShipping(@RequestBody ShippingCreateRequest request) {
        return Response.<ShippingResponse>builder()
                .result(shippingService.createShipping(request))
                .build();
    }

    /**
     * 2. Tính phí giao hàng theo địa chỉ/phương thức (xem trước, chưa gắn đơn hàng).
     */
    @PostMapping("/fee")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<BigDecimal> previewShippingFee(@RequestBody ShippingFeeRequest request) {
        return Response.<BigDecimal>builder()
                .result(shippingService.previewShippingFee(request))
                .build();
    }

    /**
     * 3. Cập nhật trạng thái giao hàng: PENDING -> SHIPPING -> DELIVERED/CANCELLED.
     */
    @PatchMapping("/{shippingId}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<ShippingResponse> updateStatus(@PathVariable UUID shippingId,
                                                    @RequestBody ShippingStatusUpdateRequest request) {
        return Response.<ShippingResponse>builder()
                .result(shippingService.updateStatus(shippingId, request))
                .build();
    }

    /**
     * 4. Theo dõi vận chuyển: trả về trạng thái + tracking number.
     */
    @GetMapping("/{shippingId}/track")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ShippingTrackResponse> trackShipment(@PathVariable UUID shippingId) {
        return Response.<ShippingTrackResponse>builder()
                .result(shippingService.trackShipment(shippingId))
                .build();
    }

    /**
     * 5. Xem danh sách giao hàng (Manager): phân trang, lọc theo trạng thái.
     */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public Response<Page<ShippingResponse>> getShippings(
            @RequestParam(required = false) ShippingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);

        return Response.<Page<ShippingResponse>>builder()
                .result(shippingService.getShippings(status, pageable))
                .build();
    }

    /**
     * 6. Cập nhật ngày giao thực tế khi hoàn tất đơn hàng.
     */
    @PatchMapping("/{shippingId}/actual-delivery")
    @PreAuthorize("hasRole('MANAGER')")
    public Response<ShippingResponse> updateActualDeliveryDate(
            @PathVariable UUID shippingId,
            @RequestBody ActualDeliveryUpdateRequest request) {
        return Response.<ShippingResponse>builder()
                .result(shippingService.updateActualDeliveryDate(shippingId, request))
                .build();
    }

    /**
     * Xem thông tin giao hàng theo orderId (khách hàng xem đơn của mình).
     */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'MANAGER')")
    public Response<ShippingResponse> getByOrderId(@PathVariable Integer orderId) {
        return Response.<ShippingResponse>builder()
                .result(shippingService.getByOrderId(orderId))
                .build();
    }
}
