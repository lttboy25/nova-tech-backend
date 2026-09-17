package nhom11.nova.controller;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.order.OrderCreateFromCartRequestDTO;
import nhom11.nova.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 17/09/2026
 */
@RestController
@RequestMapping("/api/v1/order")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/from-cart")
    public ResponseEntity<?> createOrderFromCart(Principal principal, @RequestBody OrderCreateFromCartRequestDTO requestDTO){
        String phone = principal.getName();
        return ResponseEntity.ok(orderService.createOrderFromCart(phone, requestDTO));
    }
}
