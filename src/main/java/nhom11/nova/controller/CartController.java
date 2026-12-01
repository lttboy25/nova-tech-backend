package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.service.CartService;
import nhom11.nova.dto.auth.response.Response;
import nhom11.nova.dto.cart.CartResponseDTO;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public Response<CartResponseDTO> getCartByUserId(Principal principal){
        String email = principal.getName();
        return Response.success("Lấy giỏ hàng thành công", cartService.getCartByUserId(email));
    }

    @PutMapping("/product/{productId}")
    public Response<CartResponseDTO> addProductInCart(Principal principal, @PathVariable String productId,
                                                      @RequestParam(required = false) UUID variantId){
        String email = principal.getName();
        return Response.success("Thêm sản phẩm vào giỏ hàng thành công", cartService.addProductInCart(email,UUID.fromString(productId), variantId));
    }

    @DeleteMapping("/product/{productId}")
    public Response<CartResponseDTO> deleteProductInCart(Principal principal, @PathVariable String productId,
                                                         @RequestParam(required = false) UUID variantId){
        String email = principal.getName();
        return Response.success("Xóa sản phẩm khỏi giỏ hàng thành công", cartService.deleteProductInCart(email,UUID.fromString(productId), variantId));
    }

    @PatchMapping()
    public Response<CartResponseDTO> updateQuantityForCart(Principal principal, @RequestParam String cartItem, @RequestParam Integer quantity){
        String email = principal.getName();
        return Response.success("Cập nhật số lượng thành công", cartService.updateQuantityForCart(email, UUID.fromString(cartItem),quantity));
    }

    @DeleteMapping
    public Response<CartResponseDTO> clearCart(Principal principal) {
        return Response.success("Xóa toàn bộ giỏ hàng thành công",
                cartService.clearCart(principal.getName()));
    }
}
