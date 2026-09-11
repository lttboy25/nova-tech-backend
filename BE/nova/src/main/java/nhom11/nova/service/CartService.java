package nhom11.nova.service;

import nhom11.nova.dto.cart.CartResponseDTO;

import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
public interface CartService {
    CartResponseDTO getCartByUserId(String phone);
    CartResponseDTO addProductInCart(String phone,UUID productId);
    CartResponseDTO deleteProductInCart(String phone, UUID productId);
    CartResponseDTO updateQuantityForCart(String phone, UUID cartItemId, Integer number);
}
