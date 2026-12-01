package nhom11.nova.service;

import nhom11.nova.dto.cart.CartResponseDTO;

import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
public interface CartService {
    CartResponseDTO getCartByUserId(String email);
    CartResponseDTO addProductInCart(String email, UUID productId, UUID variantId);
    CartResponseDTO deleteProductInCart(String email, UUID productId, UUID variantId);
    CartResponseDTO updateQuantityForCart(String email, UUID cartItemId, Integer number);
    CartResponseDTO clearCart(String email);
}
