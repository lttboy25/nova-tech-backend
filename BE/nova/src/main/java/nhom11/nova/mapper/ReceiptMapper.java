package nhom11.nova.mapper;

import nhom11.nova.dto.receipt.ReceiptResponseDTO;
import nhom11.nova.entity.Order;
import nhom11.nova.entity.Receipt;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 23/09/2026
 */
@Mapper(componentModel = "spring")
public interface ReceiptMapper {
    @Mapping(source = "payment.paymentId", target = "paymentId")
    @Mapping(source = "payment.paymentDate", target = "paymentDate")
    @Mapping(source = "payment.paymentMethod", target = "paymentMethod")
    @Mapping(source = "payment.status", target = "status")
    @Mapping(source = "payment.order.orderId", target = "orderId")
    @Mapping(source = "payment.order.user.fullName", target = "customerName")
    @Mapping(source = "payment.order.user.email", target = "customerEmail")
    ReceiptResponseDTO toReceiptResponseDTO(Receipt receipt);
}
