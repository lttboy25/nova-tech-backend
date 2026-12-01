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
    @Mapping(source = "variant.variantId", target = "variantId")
    @Mapping(source = "variant.name", target = "variantName")
    @Mapping(target = "stock", expression = "java(cartItem.availableStock())")
    @Mapping(target = "imageUrl", expression = "java(getPrimaryImageUrl(cartItem))")
    @Mapping(target = "subtotal", expression = "java(cartItem.calculateSubtotal())")
    CartItemResponseDTO toResponseDTO(CartItem cartItem);

    default  String getPrimaryImageUrl(CartItem cartItem){
        // Biến thể có ảnh riêng (vd màu Trắng) -> dùng ảnh đó
        if (cartItem.getVariant() != null && cartItem.getVariant().getImageUrl() != null) {
            return cartItem.getVariant().getImageUrl();
        }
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
