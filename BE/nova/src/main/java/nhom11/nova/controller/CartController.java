package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public ResponseEntity<?> getCartByUserId(Principal principal){
        String phone = principal.getName();
        return ResponseEntity.ok(cartService.getCartByUserId(phone));
    }

    @PutMapping("/product/{productId}")
    public ResponseEntity<?> addProductInCart(Principal principal, @PathVariable String productId){
        String phone = principal.getName();
        return ResponseEntity.ok(cartService.addProductInCart(phone,UUID.fromString(productId)));
    }

    @DeleteMapping("/product/{productId}")
    public ResponseEntity<?> deleteProductInCart(Principal principal, @PathVariable String productId){
        String phone = principal.getName();
        return ResponseEntity.ok(cartService.deleteProductInCart(phone,UUID.fromString(productId)));
    }

    @PatchMapping()
    public ResponseEntity<?> updateQuantityForCart(Principal principal, @RequestParam String cartItem, @RequestParam Integer quantity){
        String phone = principal.getName();
        return ResponseEntity.ok(cartService.updateQuantityForCart(phone, UUID.fromString(cartItem),quantity));
    }
}
