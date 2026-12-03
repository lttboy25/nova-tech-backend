package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.entity.Order;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import nhom11.nova.entity.Shipping;
import nhom11.nova.enums.OrderStatus;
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
import nhom11.nova.util.OrderIdValidator;
import nhom11.nova.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
        ensureOrderNotCancelled(order);

        if (shippingRepository.findByOrder_OrderId(order.getOrderId()).isPresent()) {
            throw new AppException(ErrorCode.SHIPPING_ALREADY_EXISTS);
        }

        Shipping shipping = Shipping.builder()
                .order(order)
                .recipientName(request.getRecipientName())
                .recipientPhone(request.getRecipientPhone())
                .shippingAddress(request.getShippingAddress())
                .shippingMethod(request.getShippingMethod().trim().toUpperCase())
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

        ShippingStatus next = request.getStatus();
        if (next == null) {
            throw new AppException(ErrorCode.INVALID_KEY, "Trạng thái giao hàng không được để trống");
        }

        // Gửi lại đúng trạng thái hiện tại: không đổi gì
        if (next == shipping.getStatus()) {
            return toResponse(shipping);
        }

        if (next != ShippingStatus.CANCELLED) {
            ensureOrderNotCancelled(shipping.getOrder());
        }

        // Không hủy vận đơn riêng lẻ: hủy ở đây thì đơn hàng vẫn chạy tiếp, kho không được hoàn -> lệch dữ liệu.
        // Hủy đơn ở trang Quản lý đơn hàng: OrderServiceImpl hoàn kho và tự hủy vận đơn đi kèm.
        if (next == ShippingStatus.CANCELLED
                && shipping.getOrder().getStatus() != OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.SHIPPING_INVALID_TRANSITION,
                    "Muốn hủy giao hàng, hãy hủy đơn " + shipping.getOrder().getOrderId()
                            + " ở trang Quản lý đơn hàng (hệ thống sẽ hoàn kho và hủy vận đơn)");
        }

        // Bắt đầu giao: đơn hàng phải được Manager xác nhận (CONFIRMED) trước,
        // không cho nhảy thẳng từ "Chờ xử lý" sang "Đang giao" (luồng PENDING -> CONFIRMED -> SHIPPING)
        if (next == ShippingStatus.SHIPPING && shipping.getOrder().getStatus() == OrderStatus.PENDING) {
            throw new AppException(ErrorCode.SHIPPING_INVALID_TRANSITION,
                    "Đơn hàng " + shipping.getOrder().getOrderId()
                            + " chưa được xác nhận. Vui lòng xác nhận đơn hàng trước khi giao");
        }

        if (!shipping.canTransitionTo(next)) {
            throw new AppException(ErrorCode.SHIPPING_INVALID_TRANSITION,
                    "Không thể chuyển trạng thái giao hàng từ " + shipping.getStatus() + " sang " + next
                            + ". Luồng hợp lệ: PENDING → SHIPPING → DELIVERED, hoặc CANCELLED khi chưa giao");
        }

        shipping.updateStatus(next);
        syncOrderAfterShippingUpdate(shipping);
        return toResponse(shippingRepository.save(shipping));
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public ShippingResponse updateActualDeliveryDate(UUID shippingId, ActualDeliveryUpdateRequest request) {
        Shipping shipping = shippingRepository.findById(shippingId)
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPING_NOT_FOUND));

        LocalDateTime actual = request.getActualDeliveryDate();
        if (actual == null) {
            throw new AppException(ErrorCode.INVALID_KEY, "Ngày giao thực tế (actualDeliveryDate) không được để trống");
        }

        ensureOrderNotCancelled(shipping.getOrder());
        if (shipping.getStatus() == ShippingStatus.CANCELLED) {
            throw new AppException(ErrorCode.SHIPPING_INVALID_TRANSITION,
                    "Vận đơn đã hủy, không thể ghi nhận ngày giao thực tế");
        }

        // Cho lệch 5 phút để không chặn nhầm khi đồng hồ máy khách nhanh hơn máy chủ một chút
        if (actual.isAfter(LocalDateTime.now().plusMinutes(5))) {
            throw new AppException(ErrorCode.INVALID_DELIVERY_DATE,
                    "Ngày giao thực tế không được ở tương lai");
        }

        // So theo ngày (không theo giờ): giao trong cùng ngày đặt hàng vẫn hợp lệ
        LocalDateTime orderDate = shipping.getOrder().getOrderDate();
        if (orderDate != null && actual.toLocalDate().isBefore(orderDate.toLocalDate())) {
            throw new AppException(ErrorCode.INVALID_DELIVERY_DATE,
                    "Ngày giao thực tế không được trước ngày đặt hàng ("
                            + orderDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")");
        }

        shipping.setActualDeliveryDate(actual);
        shipping.setStatus(ShippingStatus.DELIVERED);
        syncOrderAfterShippingUpdate(shipping);

        return toResponse(shippingRepository.save(shipping));
    }

    private void syncOrderAfterShippingUpdate(Shipping shipping) {
        Order order = shipping.getOrder();
        // Bắt đầu giao -> đơn chuyển sang SHIPPING (khách không còn hủy được đơn đang giao)
         // Chỉ đồng bộ từ CONFIRMED (đơn PENDING đã bị chặn ở updateStatus)
         if (shipping.getStatus() == ShippingStatus.SHIPPING
                                 && order.getStatus() == nhom11.nova.enums.OrderStatus.CONFIRMED) {
             order.setStatus(nhom11.nova.enums.OrderStatus.SHIPPING);
             orderRepository.save(order);
         }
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
    public Page<ShippingResponse> getShippings(ShippingStatus status, String keyword, Pageable pageable) {
        String kw = (keyword == null || keyword.isBlank()) ? null : "%" + keyword.trim().toLowerCase() + "%";
        return shippingRepository.search(status, kw, pageable).map(this::toResponse);
    }

    @Override
    public ShippingResponse getByOrderId(String orderId) {
        OrderIdValidator.requireValid(orderId);

        Shipping shipping = shippingRepository.findByOrder_OrderId(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.SHIPPING_NOT_FOUND,
                        "Đơn hàng chưa có thông tin giao hàng"));

        checkOwnership(shipping.getOrder());

        return toResponse(shipping);
    }

    private void ensureOrderNotCancelled(Order order) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.SHIPPING_ORDER_CANCELLED,
                    "Đơn hàng " + order.getOrderId() + " đã bị hủy, không thể tạo/cập nhật giao hàng");
        }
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
