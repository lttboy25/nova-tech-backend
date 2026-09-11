package nhom11.nova.mapper;

import nhom11.nova.dto.cart.CartResponseDTO;
import nhom11.nova.entity.Cart;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@Mapper(
        componentModel = "spring",
        uses = {CartItemMapper.class}
)
public interface CartMapper {
    @Mapping(source = "cartItems", target = "items")
    @Mapping(target = "total", expression = "java(cart.calculateTotal())")
    CartResponseDTO toResponseDTO(Cart cart);
}
