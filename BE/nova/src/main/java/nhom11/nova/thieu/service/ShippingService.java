package nhom11.nova.thieu.service;

import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.thieu.dto.request.ActualDeliveryUpdateRequest;
import nhom11.nova.thieu.dto.request.ShippingCreateRequest;
import nhom11.nova.thieu.dto.request.ShippingFeeRequest;
import nhom11.nova.thieu.dto.request.ShippingStatusUpdateRequest;
import nhom11.nova.thieu.dto.response.ShippingResponse;
import nhom11.nova.thieu.dto.response.ShippingTrackResponse;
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

    Page<ShippingResponse> getShippings(ShippingStatus status, Pageable pageable);

    ShippingResponse getByOrderId(Integer orderId);
}
