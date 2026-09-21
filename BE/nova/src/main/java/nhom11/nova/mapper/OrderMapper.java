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
    OrderResponseDTO toOrderResponseDTO(Order order);

    OrderSummaryResponseDTO toOrderSummaryResponseDTO(Order order);
}
