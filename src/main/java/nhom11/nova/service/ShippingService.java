package nhom11.nova.service;

import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.dto.ActualDeliveryUpdateRequest;
import nhom11.nova.dto.ShippingCreateRequest;
import nhom11.nova.dto.ShippingFeeRequest;
import nhom11.nova.dto.ShippingStatusUpdateRequest;
import nhom11.nova.dto.response.ShippingResponse;
import nhom11.nova.dto.response.ShippingTrackResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;

public interface ShippingService {

    ShippingResponse createShipping(ShippingCreateRequest request);

    BigDecimal previewShippingFee(ShippingFeeRequest request);

    ShippingResponse updateStatus(UUID shippingId, ShippingStatusUpdateRequest request);

    ShippingResponse updateActualDeliveryDate(UUID shippingId, ActualDeliveryUpdateRequest request);

    ShippingTrackResponse trackShipment(UUID shippingId);

    Page<ShippingResponse> getShippings(ShippingStatus status, String keyword, Pageable pageable);

    ShippingResponse getByOrderId(String orderId);
}
