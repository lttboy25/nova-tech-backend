package nhom11.nova.mapper;

import nhom11.nova.dto.order.OrderDetailResponseDTO;
import nhom11.nova.entity.CartItem;
import nhom11.nova.entity.OrderDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 12/09/2026
 */
@Mapper(componentModel = "spring")
public interface OrderDetailMapper {
    @Mapping(source = "product.price", target = "unitPrice")
    OrderDetail toOrderDetail(CartItem cartItem);

    @Mapping(source = "product.productId", target = "productId")
    @Mapping(source = "product.name", target = "name")
    @Mapping(source = "variant.variantId", target = "variantId")
    OrderDetailResponseDTO toOrderDetailResponseDTO(OrderDetail orderDetail);
}
