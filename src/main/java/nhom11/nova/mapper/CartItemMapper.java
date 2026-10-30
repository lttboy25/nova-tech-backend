package nhom11.nova.mapper;

import nhom11.nova.dto.cart.CartItemResponseDTO;
import nhom11.nova.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@Mapper(componentModel = "spring")
public interface CartItemMapper {
    @Mapping(source = "product.productId", target = "productId")
    @Mapping(source = "product.name", target = "name")
    @Mapping(target = "imageUrl", expression = "java(getPrimaryImageUrl(cartItem))")
    @Mapping(target = "subtotal", expression = "java(cartItem.calculateSubtotal())")
    CartItemResponseDTO toResponseDTO(CartItem cartItem);

    default  String getPrimaryImageUrl(CartItem cartItem){
        if(cartItem.getProduct() == null
                || cartItem.getProduct().getImages() == null){
            return null;
        }

        return cartItem.getProduct().getImages()
                .stream()
                .filter(image->image.getIsPrimary().equals(Boolean.TRUE))
                .map(image -> image.getImageUrl())
                .findFirst()
                .orElse(null);
    }
}
