package nhom11.nova.mapper;

import nhom11.nova.dto.order.OrderResponseDTO;
import nhom11.nova.dto.order.OrderSummaryResponseDTO;
import nhom11.nova.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Mapper(componentModel = "spring", uses = {OrderDetailMapper.class})
public interface OrderMapper {
    @Mapping(source = "payment.paymentId", target = "paymentId")
    @Mapping(source = "payment.paymentMethod", target = "paymentMethod")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.phone", target = "phone")
    @Mapping(source = "shipping.shippingId", target = "shippingId")
    @Mapping(source = "shipping.recipientName", target = "recipientName")
    @Mapping(source = "user.fullName", target = "customerName")
    @Mapping(source = "user.email", target = "customerEmail")
    @Mapping(source = "payment.status", target = "paymentStatus")
    @Mapping(source = "payment.paymentDate", target = "paymentDate")
    @Mapping(source = "shipping.recipientPhone", target = "recipientPhone")
    @Mapping(source = "shipping.shippingAddress", target = "shippingAddress")
    @Mapping(source = "shipping.shippingMethod", target = "shippingMethod")
    @Mapping(source = "shipping.shippingFee", target = "shippingFee")
    @Mapping(source = "shipping.trackingNumber", target = "trackingNumber")
    @Mapping(source = "shipping.estimatedDeliveryDate", target = "estimatedDeliveryDate")
    @Mapping(source = "shipping.actualDeliveryDate", target = "actualDeliveryDate")
    @Mapping(source = "shipping.status", target = "shippingStatus")
    OrderResponseDTO toOrderResponseDTO(Order order);

    @Mapping(source = "user.fullName", target = "customerName")
    @Mapping(source = "user.email", target = "customerEmail")
    @Mapping(source = "payment.paymentMethod", target = "paymentMethod")
    @Mapping(source = "payment.status", target = "paymentStatus")
    @Mapping(target = "itemCount", expression = "java(countItems(order))")
    OrderSummaryResponseDTO toOrderSummaryResponseDTO(Order order);

    // Tổng số lượng sản phẩm trong đơn (cột SP ở màn quản lý đơn hàng)
    default Integer countItems(Order order) {
        if (order.getOrderDetails() == null) return 0;
        return order.getOrderDetails().stream()
                .mapToInt(detail -> detail.getQuantity() == null ? 0 : detail.getQuantity())
                .sum();
    }
}
