package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Order;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.entity.Shipping;
import nhom11.nova.enums.ShippingStatus;
import nhom11.nova.repository.OrderRepository;
import nhom11.nova.dto.ActualDeliveryUpdateRequest;
import nhom11.nova.dto.ShippingCreateRequest;
import nhom11.nova.dto.ShippingFeeRequest;
import nhom11.nova.dto.ShippingStatusUpdateRequest;
import nhom11.nova.dto.response.ShippingResponse;
import nhom11.nova.dto.response.ShippingTrackResponse;
import nhom11.nova.repository.ShippingRepository;
import nhom11.nova.service.ShippingService;
import nhom11.nova.service.PaymentService;
import nhom11.nova.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShippingServiceImpl implements ShippingService {

    private final ShippingRepository shippingRepository;
    private final OrderRepository orderRepository;
    private final PaymentService paymentService;

    @Override
    public ShippingResponse createShipping(ShippingCreateRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        checkOwnership(order);

        if (shippingRepository.findByOrder_OrderId(order.getOrderId()).isPresent()) {
            throw new AppException(ErrorCode.SHIPPING_ALREADY_EXISTS);
        }

        Shipping shipping = Shipping.builder()
                .order(order)
                .recipientName(request.getRecipientName())
                .recipientPhone(request.getRecipientPhone())
                .shippingAddress(request.getShippingAddress())
                .shippingMethod(request.getShippingMethod())
                .build();

        Shipping saved = shippingRepository.save(shipping);
        // Tổng tiền đơn = tiền hàng + phí vận chuyển, để thanh toán và hóa đơn tính đúng số tiền
        if (order.getPayment() == null && saved.getShippingFee() != null) {
            order.setTotalAmount(order.calculateTotal().add(saved.getShippingFee()));
            orderRepository.save(order);
        }
        return toResponse(saved);
    }

    @Override
    public BigDecimal previewShippingFee(ShippingFeeRequest request) {
        Shipping temp = Shipping.builder()
                .shippingAddress(request.getShippingAddress())
                .shippingMethod(request.getShippingMethod())
                .build();

        return temp.calculateShippingFee();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public ShippingResponse updateStatus(UUID shippingId, ShippingStatusUpdateRequest request) {
        Shipping shipping = shippingRepository.findById(shippingId)
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPING_NOT_FOUND));

        if (request.getStatus() == null) {
            throw new AppException(ErrorCode.INVALID_KEY, "Trạng thái giao hàng không được để trống");
        }

        shipping.updateStatus(request.getStatus());
        syncOrderAfterShippingUpdate(shipping);
        return toResponse(shippingRepository.save(shipping));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public ShippingResponse updateActualDeliveryDate(UUID shippingId, ActualDeliveryUpdateRequest request) {
        Shipping shipping = shippingRepository.findById(shippingId)
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPING_NOT_FOUND));

        LocalDateTime actual = request.getActualDeliveryDate() != null
                ? request.getActualDeliveryDate()
                : LocalDateTime.now();

        shipping.setActualDeliveryDate(actual);
        shipping.setStatus(ShippingStatus.DELIVERED);
        syncOrderAfterShippingUpdate(shipping);

        return toResponse(shippingRepository.save(shipping));
    }

    private void syncOrderAfterShippingUpdate(Shipping shipping) {
        Order order = shipping.getOrder();
        if (shipping.getStatus() == ShippingStatus.DELIVERED) {
            order.setStatus(nhom11.nova.enums.OrderStatus.DELIVERED);
            orderRepository.save(order);
            if (order.getPayment() != null
                    && order.getPayment().getStatus() == nhom11.nova.enums.PaymentStatus.UNPAID) {
                paymentService.confirmPayment(order.getPayment().getPaymentId());
            }
        }
    }

    @Override
    public ShippingTrackResponse trackShipment(UUID shippingId) {
        Shipping shipping = shippingRepository.findById(shippingId)
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPING_NOT_FOUND));

        checkOwnership(shipping.getOrder());

        String message = shipping.trackShipment();

        return ShippingTrackResponse.builder()
                .shippingId(shipping.getShippingId())
                .trackingNumber(shipping.getTrackingNumber())
                .status(shipping.getStatus())
                .estimatedDeliveryDate(shipping.getEstimatedDeliveryDate())
                .actualDeliveryDate(shipping.getActualDeliveryDate())
                .message(message)
                .build();
    }

    @Override
    public Page<ShippingResponse> getShippings(ShippingStatus status, Pageable pageable) {
        Page<Shipping> page = status != null
                ? shippingRepository.findByStatus(status, pageable)
                : shippingRepository.findAll(pageable);

        return page.map(this::toResponse);
    }

    @Override
    public ShippingResponse getByOrderId(String orderId) {
        Shipping shipping = shippingRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPING_NOT_FOUND,
                        "Đơn hàng chưa có thông tin giao hàng"));

        checkOwnership(shipping.getOrder());

        return toResponse(shipping);
    }

    private void checkOwnership(Order order) {
        if (!SecurityUtils.isManager() && !order.getUser().getId().equals(SecurityUtils.getCurrentUserId())) {
            throw new AppException(ErrorCode.ORDER_ACCESS_DENIED);
        }
    }

    private ShippingResponse toResponse(Shipping shipping) {
        return ShippingResponse.builder()
                .shippingId(shipping.getShippingId())
                .orderId(shipping.getOrder().getOrderId())
                .recipientName(shipping.getRecipientName())
                .recipientPhone(shipping.getRecipientPhone())
                .shippingAddress(shipping.getShippingAddress())
                .shippingMethod(shipping.getShippingMethod())
                .shippingFee(shipping.getShippingFee())
                .trackingNumber(shipping.getTrackingNumber())
                .estimatedDeliveryDate(shipping.getEstimatedDeliveryDate())
                .actualDeliveryDate(shipping.getActualDeliveryDate())
                .status(shipping.getStatus())
                .build();
    }
}
